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
import java.util.List;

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
            private final Button btnModifier = Composants.boutonActionTable("Modifier");
            private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");
            private final HBox conteneur = new HBox(8, btnModifier, btnSuppr);

            {
                btnModifier.setOnAction(e -> {
                    Passager p = getTableView().getItems().get(getIndex());
                    ouvrirDialogueModification(p);
                });

                btnSuppr.setOnAction(e -> {
                    Passager p = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer le passager " + p.getNom() + " " + p.getPrenom() + " ?")) {
                        String erreur = passagerLogique.supprimerPassager(p);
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

        tablePassagers.getColumns().setAll(List.of(colNum, colNom, colPrenom, colAdresse, colTel, colAction));
        tablePassagers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private HBox creerBarreAjout() {
        TextField nomField = new TextField(); nomField.setPromptText("Nom"); nomField.setPrefWidth(130);
        TextField prenomField = new TextField(); prenomField.setPromptText("Prénom"); prenomField.setPrefWidth(130);
        TextField adresseField = new TextField(); adresseField.setPromptText("Adresse"); adresseField.setPrefWidth(210);
        TextField telField = new TextField(); telField.setPromptText("Téléphone"); telField.setPrefWidth(130);

        MFXButton btnAjouter = new MFXButton("+ Enregistrer Passager");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            if (nomField.getText().trim().isEmpty() || prenomField.getText().trim().isEmpty()) {
                afficherErreur("Veuillez renseigner au moins le nom et le prénom du passager.");
                return;
            }
            String erreur = passagerLogique.ajouterPassager(
                    nomField.getText().trim(),
                    prenomField.getText().trim(),
                    adresseField.getText().trim(),
                    telField.getText().trim()
            );
            if (erreur == null) {
                rafraichirTableau();
                nomField.clear(); prenomField.clear(); adresseField.clear(); telField.clear();
            } else {
                afficherErreur(erreur);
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

    private void ouvrirDialogueModification(Passager passager) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier le passager #" + passager.getNum());
        dialog.setHeaderText("Modification du passager #" + passager.getNum());

        ButtonType btnEnregistrer = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnEnregistrer, ButtonType.CANCEL);

        TextField nomField = new TextField(passager.getNom() != null ? passager.getNom() : "");
        TextField prenomField = new TextField(passager.getPrenom() != null ? passager.getPrenom() : "");
        TextField adresseField = new TextField(passager.getAdresse() != null ? passager.getAdresse() : "");
        TextField telField = new TextField(passager.getTelephone() != null ? passager.getTelephone() : "");

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(16));
        grille.addRow(0, new Label("Nom :"), nomField);
        grille.addRow(1, new Label("Prénom :"), prenomField);
        grille.addRow(2, new Label("Adresse :"), adresseField);
        grille.addRow(3, new Label("Téléphone :"), telField);

        dialog.getDialogPane().setContent(grille);

        dialog.showAndWait().ifPresent(reponse -> {
            if (reponse == btnEnregistrer) {
                String erreur = passagerLogique.modifierPassager(
                        passager,
                        nomField.getText(),
                        prenomField.getText(),
                        adresseField.getText(),
                        telField.getText()
                );
                if (erreur != null) {
                    afficherErreur(erreur);
                }
                rafraichirTableau();
            }
        });
    }

    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}