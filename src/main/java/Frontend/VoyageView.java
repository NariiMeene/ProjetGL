package Frontend;

import Logique.AuthentificationLogique;
import Logique.BusLogique;
import Logique.DestinationLogique;
import Logique.VoyageLogique;
import Modeles.Bus;
import Modeles.Destination;
import Modeles.Voyage;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ui.ComboRecherche;
import ui.Composants;
import ui.Theme;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;
import java.util.stream.Collectors;

public class VoyageView extends VBox {

    private final VoyageLogique voyageLogique = new VoyageLogique();
    private final BusLogique busLogique = new BusLogique();
    private final DestinationLogique destinationLogique = new DestinationLogique();
    private final TableView<Voyage> tableVoyages = new TableView<>();
    private final TextField champRecherche = Composants.champRecherche("Code, ville, date, heure ou matricule...");

    public VoyageView() {
        super(18);
        setPadding(new Insets(24));

        boolean estGerant = AuthentificationLogique.estAdminConnecte();

        Label titre = new Label(estGerant ? "Gestion des Voyages" : "Consultation des Voyages");
        titre.setStyle(Theme.TITRE_PAGE);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox enTete = new HBox(12, titre, espace, champRecherche);
        enTete.setAlignment(Pos.CENTER_LEFT);

        configurerTableau(estGerant);
        rafraichirTableau();
        VBox.setVgrow(tableVoyages, Priority.ALWAYS);

        getChildren().addAll(enTete, tableVoyages);

        if (estGerant) {
            getChildren().add(creerBarreAjout());
        }
    }

    private void configurerTableau(boolean estGerant) {
        TableColumn<Voyage, Integer> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(new PropertyValueFactory<>("codevoyage"));

        TableColumn<Voyage, String> colCodeDest = new TableColumn<>("Code Dest");
        colCodeDest.setCellValueFactory(new PropertyValueFactory<>("codeDest"));

        TableColumn<Voyage, LocalDate> colDate = new TableColumn<>("Date de départ");
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));

        TableColumn<Voyage, LocalTime> colHeure = new TableColumn<>("Heure");
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heureDepart"));

        TableColumn<Voyage, Integer> colDuree = new TableColumn<>("Durée (jours)");
        colDuree.setCellValueFactory(new PropertyValueFactory<>("duree"));

        TableColumn<Voyage, Double> colPrix = new TableColumn<>("Prix (DA)");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        TableColumn<Voyage, Integer> colInscrits = new TableColumn<>("Passagers inscrits");
        colInscrits.setCellValueFactory(new PropertyValueFactory<>("nbpersonneInscrite"));

        TableColumn<Voyage, String> colMatricule = new TableColumn<>("Bus (Matricule)");
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));

        List<TableColumn<Voyage, ?>> colonnes = new ArrayList<>(
                List.of(colCode, colCodeDest, colDate, colHeure, colDuree, colPrix, colInscrits, colMatricule)
        );

        if (estGerant) {
            TableColumn<Voyage, Void> colAction = new TableColumn<>("Action");
            colAction.setCellFactory(param -> new TableCell<>() {
                private final Button btnModifier = Composants.boutonActionTable("Modifier");
                private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");
                private final HBox conteneur = new HBox(8, btnModifier, btnSuppr);

                {
                    btnModifier.setOnAction(e -> {
                        Voyage v = getTableView().getItems().get(getIndex());
                        ouvrirDialogueModification(v);
                    });

                    btnSuppr.setOnAction(e -> {
                        Voyage v = getTableView().getItems().get(getIndex());
                        if (v.estEnCours()) {
                            // Voyage en cours : suppression interdite (la logique renvoie le message d'erreur)
                            afficherErreur(Alert.AlertType.ERROR, "Erreur", voyageLogique.supprimerVoyage(v));
                            return;
                        }
                        int nbReservations = voyageLogique.compterReservations(v.getCodevoyage());
                        if (nbReservations > 0 && v.estTermine()) {
                            // Voyage terminé avec réservations : avertissement (historique effacé)
                            if (!Composants.confirmerAction("Voyage terminé",
                                    "Le voyage #" + v.getCodevoyage() + " est terminé et a " + nbReservations
                                    + " réservation(s) (historique).\nLa suppression effacera aussi toutes ces réservations. Continuer ?")) {
                                return;
                            }
                        } else if (nbReservations > 0) {
                            // Voyage à venir avec réservations : avertissement
                            if (!Composants.confirmerAction("Voyage avec réservations",
                                    "Le voyage #" + v.getCodevoyage() + " a " + nbReservations
                                    + " réservation(s).\nElles seront toutes supprimées. Continuer ?")) {
                                return;
                            }
                        } else if (!Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer le voyage #" + v.getCodevoyage() + " ?")) {
                            return;
                        }
                        String erreur = voyageLogique.supprimerVoyage(v);
                        if (erreur == null) {
                            rafraichirTableau();
                        } else {
                            afficherErreur(Alert.AlertType.ERROR, "Erreur", erreur);
                        }
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : conteneur);
                }
            });
            colonnes.add(colAction);
        }

        tableVoyages.getColumns().setAll(colonnes);
        tableVoyages.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private VBox creerBarreAjout() {
        // Un voyage peut avoir UNE ou PLUSIEURS destinations : on les accumule ici
        List<Destination> destChoisies = new ArrayList<>();
        FlowPane puces = new FlowPane(6, 6);
        rafraichirPuces(puces, destChoisies);

        ComboRecherche<Destination> destCombo = new ComboRecherche<>(Destination::toString,
                d -> java.util.Arrays.asList(String.valueOf(d.getCode()), d.getNomVille()));
        destCombo.setElements(destinationLogique.getToutesLesDestinations());
        destCombo.setPromptText("Ajouter une destination (choisir ou chercher)");
        destCombo.setPrefWidth(280);
        // Quand on choisit une destination : elle est ajoutée au voyage, puis le champ se vide
        destCombo.valueProperty().addListener((obs, ancien, nouvelle) -> {
            if (nouvelle == null) return;
            boolean dejaLa = destChoisies.stream().anyMatch(d -> d.getCode() == nouvelle.getCode());
            if (!dejaLa) {
                destChoisies.add(nouvelle);
                rafraichirPuces(puces, destChoisies);
            }
            Platform.runLater(destCombo::reinitialiser);
        });

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        datePicker.setPromptText("Date départ");
        datePicker.setPrefWidth(135);

        TextField heureField = new TextField();
        heureField.setPromptText("Heure (HH:mm)");
        heureField.setPrefWidth(115);

        TextField dureeField = new TextField();
        dureeField.setPromptText("Durée (jours)");
        dureeField.setPrefWidth(85);

        TextField prixField = new TextField();
        prixField.setPromptText("Prix (DA)");
        prixField.setPrefWidth(95);

        ComboRecherche<Bus> busCombo = new ComboRecherche<>(Bus::toString,
                b -> java.util.Arrays.asList(b.getMatricule(), b.getMarque(), b.getModele(), String.valueOf(b.getNbplaces())));
        busCombo.setElements(busLogique.getTousLesBus().stream()
                .filter(b -> "En service".equalsIgnoreCase(b.getEtat()))
                .collect(Collectors.toList()));
        busCombo.setPromptText("Bus en service (choisir ou chercher)");
        busCombo.setPrefWidth(250);

        MFXButton btnAjouter = new MFXButton("+ Ajouter");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            try {
                LocalDate date = datePicker.getValue();
                LocalTime heure = LocalTime.parse(heureField.getText().trim());
                int duree = Integer.parseInt(dureeField.getText().trim());
                double prix = Double.parseDouble(prixField.getText().trim());
                Bus busSelectionne = busCombo.getValue();

                if (destChoisies.isEmpty() || date == null || busSelectionne == null) {
                    afficherErreur(Alert.AlertType.WARNING, "Champs invalides", "Veuillez choisir au moins une destination, une date et un bus.");
                    return;
                }

                String erreur = voyageLogique.ajouterVoyage(date, heure, duree, prix, busSelectionne.getMatricule(),
                        new ArrayList<>(destChoisies));
                if (erreur == null) {
                    rafraichirTableau();
                    destChoisies.clear();
                    rafraichirPuces(puces, destChoisies);
                    destCombo.reinitialiser();
                    heureField.clear();
                    dureeField.clear();
                    prixField.clear();
                    busCombo.reinitialiser();
                } else {
                    afficherErreur(Alert.AlertType.WARNING, "Voyage non créé", erreur);
                }
            } catch (DateTimeParseException ex) {
                afficherErreur(Alert.AlertType.WARNING, "Heure invalide", "Format d'heure attendu : HH:mm (ex: 08:30).");
            } catch (NumberFormatException ex) {
                afficherErreur(Alert.AlertType.WARNING, "Saisie invalide", "Veuillez saisir des valeurs numériques valides pour la durée et le prix.");
            }
        });

        HBox ligne = new HBox(8, destCombo, datePicker, heureField, dureeField, prixField, busCombo, btnAjouter);
        ligne.setAlignment(Pos.CENTER_LEFT);
        return new VBox(8, puces, ligne);
    }

    // Affiche les destinations choisies sous forme de puces ; cliquer sur une puce la retire
    private void rafraichirPuces(FlowPane puces, List<Destination> destChoisies) {
        puces.getChildren().clear();
        if (destChoisies.isEmpty()) {
            Label vide = new Label("Aucune destination choisie.");
            vide.setStyle("-fx-text-fill: #94a3b8;");
            puces.getChildren().add(vide);
            return;
        }
        for (Destination d : new ArrayList<>(destChoisies)) {
            Button puce = Composants.boutonActionTable(d.getNomVille() + "  \u00D7");
            puce.setOnAction(e -> {
                destChoisies.remove(d);
                rafraichirPuces(puces, destChoisies);
            });
            puces.getChildren().add(puce);
        }
    }

    private void ouvrirDialogueModification(Voyage voyage) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier le voyage #" + voyage.getCodevoyage());
        dialog.setHeaderText("Modification du voyage #" + voyage.getCodevoyage());

        ButtonType btnEnregistrer = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnEnregistrer, ButtonType.CANCEL);

        // Destinations : sélection multiple + champ de recherche au-dessus de la liste.
        // "choisies" garde les destinations cochées même si la recherche les masque temporairement.
        List<Destination> toutesDestinations = destinationLogique.getToutesLesDestinations();
        Set<Integer> choisies = new LinkedHashSet<>();
        for (Destination actuelle : voyage.getDestinations()) {
            choisies.add(actuelle.getCode());
        }

        FilteredList<Destination> destFiltrees = new FilteredList<>(
                FXCollections.observableArrayList(toutesDestinations), d -> true);
        ListView<Destination> destList = new ListView<>(destFiltrees);
        destList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        destList.setPrefHeight(110);

        boolean[] miseAJour = {false};
        Runnable restaurerSelection = () -> {
            miseAJour[0] = true;
            destList.getSelectionModel().clearSelection();
            for (int i = 0; i < destFiltrees.size(); i++) {
                if (choisies.contains(destFiltrees.get(i).getCode())) {
                    destList.getSelectionModel().select(i);
                }
            }
            miseAJour[0] = false;
        };
        restaurerSelection.run();

        destList.getSelectionModel().getSelectedItems().addListener((ListChangeListener<Destination>) c -> {
            if (miseAJour[0]) return;
            // on met à jour uniquement les destinations visibles dans la liste
            for (Destination d : destFiltrees) {
                if (destList.getSelectionModel().getSelectedItems().contains(d)) {
                    choisies.add(d.getCode());
                } else {
                    choisies.remove(d.getCode());
                }
            }
        });

        TextField rechercheDest = new TextField();
        rechercheDest.setPromptText("Chercher une destination...");
        rechercheDest.textProperty().addListener((obs, ancien, nouveau) -> {
            destFiltrees.setPredicate(d -> ComboRecherche.correspond(nouveau,
                    java.util.Arrays.asList(String.valueOf(d.getCode()), d.getNomVille())));
            restaurerSelection.run();
        });
        VBox blocDestinations = new VBox(6, rechercheDest, destList);

        DatePicker datePicker = new DatePicker(voyage.getDateDepart());
        LocalTime heureActuelle = voyage.getHeureDepart() != null ? voyage.getHeureDepart() : Voyage.HEURE_DEFAUT;
        TextField heureField = new TextField(heureActuelle.format(DateTimeFormatter.ofPattern("HH:mm")));
        TextField dureeField = new TextField(String.valueOf(voyage.getDuree()));
        TextField prixField = new TextField(String.valueOf(voyage.getPrix()));

        List<Bus> busEnService = busLogique.getTousLesBus().stream()
                .filter(b -> "En service".equalsIgnoreCase(b.getEtat()))
                .collect(Collectors.toList());
        ComboRecherche<Bus> busCombo = new ComboRecherche<>(Bus::toString,
                b -> java.util.Arrays.asList(b.getMatricule(), b.getMarque(), b.getModele(), String.valueOf(b.getNbplaces())));
        busCombo.setElements(busEnService);
        busCombo.setPromptText("Choisir ou chercher un bus...");
        busCombo.setPrefWidth(300);
        busEnService.stream()
                .filter(b -> b.getMatricule().equals(voyage.getMatricule()))
                .findFirst()
                .ifPresent(busCombo::setValue);

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(16));
        grille.addRow(0, new Label("Destination(s) :"), blocDestinations);
        grille.addRow(1, new Label("Date de départ :"), datePicker);
        grille.addRow(2, new Label("Heure (HH:mm) :"), heureField);
        grille.addRow(3, new Label("Durée (jours) :"), dureeField);
        grille.addRow(4, new Label("Prix (DA) :"), prixField);
        grille.addRow(5, new Label("Bus :"), busCombo);

        dialog.getDialogPane().setContent(grille);

        dialog.showAndWait().ifPresent(reponse -> {
            if (reponse == btnEnregistrer) {
                try {
                    LocalTime heure = LocalTime.parse(heureField.getText().trim());
                    int duree = Integer.parseInt(dureeField.getText().trim());
                    double prix = Double.parseDouble(prixField.getText().trim());

                    if (datePicker.getValue() == null || busCombo.getValue() == null
                            || choisies.isEmpty()) {
                        afficherErreur(Alert.AlertType.WARNING, "Champs invalides",
                                "Veuillez choisir au moins une destination, une date et un bus.");
                        return;
                    }

                    String erreur = voyageLogique.modifierVoyage(voyage, datePicker.getValue(), heure, duree, prix,
                            busCombo.getValue().getMatricule(),
                            toutesDestinations.stream()
                                    .filter(d -> choisies.contains(d.getCode()))
                                    .collect(Collectors.toList()));
                    if (erreur != null) {
                        afficherErreur(Alert.AlertType.WARNING, "Voyage non modifié", erreur);
                    }
                    rafraichirTableau();
                } catch (DateTimeParseException ex) {
                    afficherErreur(Alert.AlertType.WARNING, "Heure invalide", "Format d'heure attendu : HH:mm (ex: 08:30).");
                } catch (NumberFormatException ex) {
                    afficherErreur(Alert.AlertType.WARNING, "Saisie invalide", "Veuillez saisir des valeurs numériques valides pour la durée et le prix.");
                }
            }
        });
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText();
        tableVoyages.setItems(FXCollections.observableArrayList(
                voyageLogique.rechercherVoyages(requete)
        ));
    }

    private void afficherErreur(Alert.AlertType type, String titre, String message) {
        Alert alerte = new Alert(type);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}