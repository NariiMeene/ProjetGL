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

    public PassagersView() {
        super(18);
        setPadding(new Insets(24));

        // 1. Titre
        Label titre = new Label("Gestion des Passagers");
        titre.setStyle(Theme.TITRE_PAGE);

        // 2. Barre de recherche rapide
        TextField champRecherche = new TextField();
        champRecherche.setPromptText("Rechercher par nom, téléphone ou CNI...");
        champRecherche.setPrefWidth(320);
        champRecherche.setStyle(Theme.underline_field);

        MFXButton btnRechercher = new MFXButton("Rechercher");
        btnRechercher.setStyle(Theme.BTN_PRIMAIRE);
        btnRechercher.setOnAction(e -> rafraichirTableau(champRecherche.getText()));

        HBox barreRecherche = new HBox(15, champRecherche, btnRechercher);
        barreRecherche.setAlignment(Pos.CENTER_LEFT);

        // 3. Tableau des passagers
        configurerTableau();
        rafraichirTableau("");
        VBox.setVgrow(tablePassagers, Priority.ALWAYS);

        // 4. Formulaire d'enregistrement d'un nouveau passager (Agent + Gérant)
        getChildren().addAll(titre, barreRecherche, tablePassagers, creerBarreAjout());
    }

    private void configurerTableau() {
        TableColumn<Passager, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Passager, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        TableColumn<Passager, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));

        TableColumn<Passager, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        TableColumn<Passager, String> colPiece = new TableColumn<>("Pièce d'identité");
        colPiece.setCellValueFactory(new PropertyValueFactory<>("numeroPieceIdentite"));

        TableColumn<Passager, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(param -> new TableCell<>() {
           private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");
            {
                btnSuppr.setOnAction(e -> {
                    Passager p = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer ce passager ?")) {
                        passagerLogique.supprimerPassager(p);
                        rafraichirTableau("");
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnSuppr);
            }
        });

        tablePassagers.getColumns().addAll(colId, colNom, colPrenom, colTel, colPiece, colAction);
        tablePassagers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private HBox creerBarreAjout() {
        TextField nomField = new TextField(); nomField.setPromptText("Nom"); nomField.setPrefWidth(140);
        TextField prenomField = new TextField(); prenomField.setPromptText("Prénom"); prenomField.setPrefWidth(140);
        TextField telField = new TextField(); telField.setPromptText("Téléphone"); telField.setPrefWidth(140);
        TextField pieceField = new TextField(); pieceField.setPromptText("N° CNI / Passeport"); pieceField.setPrefWidth(160);

        MFXButton btnAjouter = new MFXButton("+ Enregistrer Passager");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            if (!nomField.getText().trim().isEmpty() && !prenomField.getText().trim().isEmpty()) {
                String nouvelId = "PAS-0" + (passagerLogique.getTousLesPassagers().size() + 1);
                Passager p = new Passager(
                        nouvelId,
                        nomField.getText().trim(),
                        prenomField.getText().trim(),
                        telField.getText().trim(),
                        pieceField.getText().trim()
                );
                passagerLogique.ajouterPassager(p);
                rafraichirTableau("");
                nomField.clear(); prenomField.clear(); telField.clear(); pieceField.clear();
            }
        });

        HBox box = new HBox(10, nomField, prenomField, telField, pieceField, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau(String requete) {
        tablePassagers.setItems(FXCollections.observableArrayList(
                passagerLogique.rechercherPassagers(requete)
        ));
    }
}