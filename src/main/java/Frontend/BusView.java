package Frontend;

import Logique.BusLogique;
import Modeles.Bus;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import ui.Composants;
import ui.Theme;
import java.util.List;
import java.util.stream.Collectors;

public class BusView extends VBox {

    private final BusLogique busLogique = new BusLogique();
    private final TableView<Bus> tableBus = new TableView<>();
    private final TextField champRecherche = Composants.champRecherche("Matricule, marque, modèle ou état...");

    public BusView() {
        super(18);
        setPadding(new Insets(24));

        // 1. En-tête : Titre à gauche + Recherche rapide instantanée à droite
        Label titre = new Label("Gestion du Parc de Bus");
        titre.setStyle(Theme.TITRE_PAGE);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        HBox enTete = new HBox(12, titre, espace, champRecherche);
        enTete.setAlignment(Pos.CENTER_LEFT);

        // 2. Tableau des bus
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tableBus, Priority.ALWAYS);

        // 3. Barre d'ajout d'un nouveau bus
        getChildren().addAll(enTete, tableBus, creerBarreAjout());
    }

    private void configurerTableau() {
        TableColumn<Bus, String> colMatricule = new TableColumn<>("Matricule");
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));

        TableColumn<Bus, String> colMarque = new TableColumn<>("Marque");
        colMarque.setCellValueFactory(new PropertyValueFactory<>("marque"));

        TableColumn<Bus, String> colModele = new TableColumn<>("Modèle");
        colModele.setCellValueFactory(new PropertyValueFactory<>("modele"));

        TableColumn<Bus, Integer> colNbPlaces = new TableColumn<>("Capacité");
        colNbPlaces.setCellValueFactory(new PropertyValueFactory<>("nbplaces"));

        TableColumn<Bus, String> colEtat = new TableColumn<>("État");
        colEtat.setCellValueFactory(new PropertyValueFactory<>("etat"));

        TableColumn<Bus, Void> colActions = new TableColumn<>("Actions");
        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnModifier = Composants.boutonActionTable("Modifier");
            private final Button btnEtat = Composants.boutonActionTable("Changer état");
            private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");
            private final HBox conteneur = new HBox(8, btnModifier, btnEtat, btnSuppr);

            {
                btnModifier.setOnAction(e -> {
                    Bus b = getTableView().getItems().get(getIndex());
                    ouvrirDialogueModification(b);
                });

                btnEtat.setOnAction(e -> {
                    Bus b = getTableView().getItems().get(getIndex());
                    String erreur = busLogique.basculerEtat(b);
                    if (erreur == null) {
                        rafraichirTableau();
                    } else {
                        afficherErreur(erreur);
                    }
                });

                btnSuppr.setOnAction(e -> {
                    Bus b = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer le bus " + b.getMatricule() + " ?")) {
                        String erreur = busLogique.supprimerBus(b);
                        if (erreur == null) {
                            rafraichirTableau();
                        } else {
                            afficherErreur(erreur);
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : conteneur);
            }
        });

        tableBus.getColumns().setAll(List.of(colMatricule, colMarque, colModele, colNbPlaces, colEtat, colActions));
        tableBus.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void ouvrirDialogueModification(Bus bus) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier le bus " + bus.getMatricule());
        dialog.setHeaderText("Modification des informations du bus " + bus.getMatricule());

        ButtonType btnEnregistrer = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnEnregistrer, ButtonType.CANCEL);

        TextField matField = new TextField(bus.getMatricule());
        matField.setDisable(true);
        TextField marqField = new TextField(bus.getMarque());
        TextField modField = new TextField(bus.getModele());
        TextField capField = new TextField(String.valueOf(bus.getNbplaces()));

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(16));
        grille.addRow(0, new Label("Matricule :"), matField);
        grille.addRow(1, new Label("Marque :"), marqField);
        grille.addRow(2, new Label("Modèle :"), modField);
        grille.addRow(3, new Label("Capacité :"), capField);

        dialog.getDialogPane().setContent(grille);

        dialog.showAndWait().ifPresent(reponse -> {
            if (reponse == btnEnregistrer) {
                try {
                    int nbPlaces = Integer.parseInt(capField.getText().trim());
                    bus.setMarque(marqField.getText());
                    bus.setModele(modField.getText());
                    bus.setNbplaces(nbPlaces);

                    String erreur = busLogique.modifierBus(bus);
                    if (erreur == null) {
                        rafraichirTableau();
                    } else {
                        afficherErreur(erreur);
                        rafraichirTableau();
                    }
                } catch (NumberFormatException ex) {
                    afficherErreur("Veuillez saisir un nombre valide pour la capacité.");
                }
            }
        });
    }

    private HBox creerBarreAjout() {
        TextField matField = new TextField(); matField.setPromptText("Matricule (ex: 01234-126-06)"); matField.setPrefWidth(180);
        TextField marqField = new TextField(); marqField.setPromptText("Marque (ex: Mercedes)"); marqField.setPrefWidth(150);
        TextField modField = new TextField(); modField.setPromptText("Modèle (ex: Travego)"); modField.setPrefWidth(150);
        TextField capField = new TextField(); capField.setPromptText("Nb places"); capField.setPrefWidth(90);

        ComboBox<String> etatCombo = new ComboBox<>(FXCollections.observableArrayList("En service", "Maintenance"));
        etatCombo.setValue("En service");

        MFXButton btnAjouter = new MFXButton("+ Ajouter Bus");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            try {
                if (matField.getText().trim().isEmpty()
                        || marqField.getText().trim().isEmpty()
                        || modField.getText().trim().isEmpty()) {
                    afficherErreur("Veuillez remplir tous les champs du bus.");
                    return;
                }
                int nbPlaces = Integer.parseInt(capField.getText().trim());
                if (nbPlaces <= 0) {
                    afficherErreur("Le nombre de places doit être supérieur à 0.");
                    return;
                }

                Bus b = new Bus(
                        matField.getText().trim(),
                        marqField.getText().trim(),
                        modField.getText().trim(),
                        nbPlaces,
                        etatCombo.getValue()
                );
                if (busLogique.ajouterBus(b)) {
                    rafraichirTableau();
                    matField.clear(); marqField.clear(); modField.clear(); capField.clear();
                } else {
                    afficherErreur("Ce matricule existe déjà ou l'ajout en base a échoué.");
                }
            } catch (NumberFormatException ex) {
                afficherErreur("Veuillez saisir un nombre valide pour la capacité.");
            }
        });

        HBox box = new HBox(10, matField, marqField, modField, capField, etatCombo, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase();
        var tous = busLogique.getTousLesBus();

        if (requete.isEmpty()) {
            tableBus.setItems(FXCollections.observableArrayList(tous));
        } else {
            var filtres = tous.stream()
                    .filter(b -> (b.getMatricule() != null && b.getMatricule().toLowerCase().contains(requete))
                            || (b.getMarque() != null && b.getMarque().toLowerCase().contains(requete))
                            || (b.getModele() != null && b.getModele().toLowerCase().contains(requete))
                            || (b.getEtat() != null && b.getEtat().toLowerCase().contains(requete)))
                    .collect(Collectors.toList());
            tableBus.setItems(FXCollections.observableArrayList(filtres));
        }
        tableBus.refresh();
    }

    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}