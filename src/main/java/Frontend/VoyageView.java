package Frontend;

import Logique.AuthentificationLogique;
import Logique.BusLogique;
import Logique.DestinationLogique;
import Logique.VoyageLogique;
import Modeles.Bus;
import Modeles.Destination;
import Modeles.Voyage;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ui.Composants;
import ui.Theme;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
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

    private HBox creerBarreAjout() {
        ComboBox<Destination> destCombo = new ComboBox<>(FXCollections.observableArrayList(
                destinationLogique.getToutesLesDestinations()
        ));
        destCombo.setPromptText("Destination");
        destCombo.setPrefWidth(155);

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

        ComboBox<Bus> busCombo = new ComboBox<>(FXCollections.observableArrayList(
                busLogique.getTousLesBus().stream()
                        .filter(b -> "En service".equalsIgnoreCase(b.getEtat()))
                        .collect(Collectors.toList())
        ));
        busCombo.setPromptText("Choisir un bus en service");
        busCombo.setPrefWidth(210);

        MFXButton btnAjouter = new MFXButton("+ Ajouter");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            try {
                Destination destSelectionnee = destCombo.getValue();
                LocalDate date = datePicker.getValue();
                LocalTime heure = LocalTime.parse(heureField.getText().trim());
                int duree = Integer.parseInt(dureeField.getText().trim());
                double prix = Double.parseDouble(prixField.getText().trim());
                Bus busSelectionne = busCombo.getValue();

                if (destSelectionnee == null || date == null || busSelectionne == null) {
                    afficherErreur(Alert.AlertType.WARNING, "Champs invalides", "Veuillez remplir correctement tous les champs du voyage.");
                    return;
                }

                String erreur = voyageLogique.ajouterVoyage(date, heure, duree, prix, busSelectionne.getMatricule(),
                        Collections.singletonList(destSelectionnee));
                if (erreur == null) {
                    rafraichirTableau();
                    destCombo.getSelectionModel().clearSelection();
                    heureField.clear();
                    dureeField.clear();
                    prixField.clear();
                    busCombo.getSelectionModel().clearSelection();
                } else {
                    afficherErreur(Alert.AlertType.WARNING, "Voyage non créé", erreur);
                }
            } catch (DateTimeParseException ex) {
                afficherErreur(Alert.AlertType.WARNING, "Heure invalide", "Format d'heure attendu : HH:mm (ex: 08:30).");
            } catch (NumberFormatException ex) {
                afficherErreur(Alert.AlertType.WARNING, "Saisie invalide", "Veuillez saisir des valeurs numériques valides pour la durée et le prix.");
            }
        });

        HBox box = new HBox(8, destCombo, datePicker, heureField, dureeField, prixField, busCombo, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void ouvrirDialogueModification(Voyage voyage) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier le voyage #" + voyage.getCodevoyage());
        dialog.setHeaderText("Modification du voyage #" + voyage.getCodevoyage());

        ButtonType btnEnregistrer = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnEnregistrer, ButtonType.CANCEL);

        // Destinations : sélection multiple, les destinations actuelles du voyage sont présélectionnées
        ListView<Destination> destList = new ListView<>(
                FXCollections.observableArrayList(destinationLogique.getToutesLesDestinations()));
        destList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        destList.setPrefHeight(110);
        for (Destination d : destList.getItems()) {
            for (Destination actuelle : voyage.getDestinations()) {
                if (actuelle.getCode() == d.getCode()) {
                    destList.getSelectionModel().select(d);
                }
            }
        }

        DatePicker datePicker = new DatePicker(voyage.getDateDepart());
        LocalTime heureActuelle = voyage.getHeureDepart() != null ? voyage.getHeureDepart() : Voyage.HEURE_DEFAUT;
        TextField heureField = new TextField(heureActuelle.format(DateTimeFormatter.ofPattern("HH:mm")));
        TextField dureeField = new TextField(String.valueOf(voyage.getDuree()));
        TextField prixField = new TextField(String.valueOf(voyage.getPrix()));

        List<Bus> busEnService = busLogique.getTousLesBus().stream()
                .filter(b -> "En service".equalsIgnoreCase(b.getEtat()))
                .collect(Collectors.toList());
        ComboBox<Bus> busCombo = new ComboBox<>(FXCollections.observableArrayList(busEnService));
        busCombo.setPrefWidth(260);
        busEnService.stream()
                .filter(b -> b.getMatricule().equals(voyage.getMatricule()))
                .findFirst()
                .ifPresent(busCombo::setValue);

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(16));
        grille.addRow(0, new Label("Destination(s) :"), destList);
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
                            || destList.getSelectionModel().getSelectedItems().isEmpty()) {
                        afficherErreur(Alert.AlertType.WARNING, "Champs invalides",
                                "Veuillez choisir au moins une destination, une date et un bus.");
                        return;
                    }

                    String erreur = voyageLogique.modifierVoyage(voyage, datePicker.getValue(), heure, duree, prix,
                            busCombo.getValue().getMatricule(),
                            new ArrayList<>(destList.getSelectionModel().getSelectedItems()));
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