package Frontend;

import Logique.PassagerLogique;
import Modeles.Passager;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import ui.Composants;
import ui.Theme;


public class PassagersView extends VBox {

    private final PassagerLogique passagerLogique = new PassagerLogique();
    private final TableView<Passager> tablePassagers = new TableView<>();
    private final TextField champRecherche = Composants.champRecherche("N°, nom, prénom, adresse ou tél...");

    public PassagersView() {
        super(18);
        setPadding(new Insets(24));

        // 1. En-tête : Titre à gauche + Recherche rapide instantanée à droite
        Label titre = new Label("Gestion des Passagers");
        titre.setStyle(Theme.TITRE_PAGE);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        HBox enTete = new HBox(12, titre, espace, champRecherche);
        enTete.setAlignment(Pos.CENTER_LEFT);

        // 2. Tableau des passagers (Num, Nom, Prénom, Adresse, Téléphone)
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tablePassagers, Priority.ALWAYS);

        // 3. Formulaire d'enregistrement d'un nouveau passager
        getChildren().addAll(enTete, tablePassagers, creerBarreAjout());
    }

    private void configurerTableau() {
        TableColumn<Passager, Integer> colNum = new TableColumn<>("Num");
        colNum.setCellValueFactory(new PropertyValueFactory<>("num"));

        TableColumn<Passager, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        TableColumn<Passager, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));

        TableColumn<Passager, String> colAdresse = new TableColumn<>("Adresse");
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));

        TableColumn<Passager, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        TableColumn<Passager, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");

            {
                btnSuppr.setOnAction(e -> {
                    Passager p = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer le passager " + p.getNom() + " " + p.getPrenom() + " ?")) {
                        passagerLogique.supprimerPassager(p);
                        rafraichirTableau();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnSuppr);
            }
        });

        tablePassagers.getColumns().addAll(colNum, colNom, colPrenom, colAdresse, colTel, colAction);
        tablePassagers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private HBox creerBarreAjout() {
        TextField nomField = new TextField(); nomField.setPromptText("Nom"); nomField.setPrefWidth(130);
        TextField prenomField = new TextField(); prenomField.setPromptText("Prénom"); prenomField.setPrefWidth(130);
        TextField adresseField = new TextField(); adresseField.setPromptText("Adresse"); adresseField.setPrefWidth(210);
        TextField telField = new TextField(); telField.setPromptText("Téléphone"); telField.setPrefWidth(130);

        MFXButton btnAjouter = new MFXButton("+ Enregistrer Passager");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            if (!nomField.getText().trim().isEmpty() && !prenomField.getText().trim().isEmpty()) {
                passagerLogique.ajouterPassager(
                        nomField.getText().trim(),
                        prenomField.getText().trim(),
                        adresseField.getText().trim(),
                        telField.getText().trim()
                );
                rafraichirTableau();
                nomField.clear(); prenomField.clear(); adresseField.clear(); telField.clear();
            }
        });

        HBox box = new HBox(10, nomField, prenomField, adresseField, telField, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText();
        tablePassagers.setItems(FXCollections.observableArrayList(
                passagerLogique.rechercherPassagers(requete)
        ));
    }
}