package Frontend;

import Logique.AuthentificationLogique;
import Modeles.Utilisateur;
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

public class AdministrationView extends VBox {

    private final AuthentificationLogique authLogique = new AuthentificationLogique();
    private final TableView<Utilisateur> tableUtilisateurs = new TableView<>();
    private final Label messageErreur = new Label();
    private final TextField champRecherche = Composants.champRecherche("ID ou identifiant agent...");

    public AdministrationView() {
        super(18);
        setPadding(new Insets(24));

        // 1. En-tête : Titre à gauche + Recherche rapide instantanée à droite
        Label titre = new Label("Gestion des Comptes Agents");
        titre.setStyle(Theme.TITRE_PAGE);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        HBox enTete = new HBox(12, titre, espace, champRecherche);
        enTete.setAlignment(Pos.CENTER_LEFT);

        // 2. Tableau des comptes agents
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tableUtilisateurs, Priority.ALWAYS);

        // 3. Formulaire de création d'un compte agent
        messageErreur.setStyle(Theme.MESSAGE_ERREUR);
        messageErreur.setVisible(false);

        getChildren().addAll(enTete, tableUtilisateurs, messageErreur, creerBarreAjout());
    }

    private void configurerTableau() {
        TableColumn<Utilisateur, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Utilisateur, String> colUser = new TableColumn<>("Identifiant Agent");
        colUser.setCellValueFactory(new PropertyValueFactory<>("login"));

        TableColumn<Utilisateur, String> colRole = new TableColumn<>("Rôle");
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        TableColumn<Utilisateur, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");

            {
                btnSuppr.setOnAction(e -> {
                    Utilisateur u = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer l'agent " + u.getLogin() + " ?")) {
                        String erreur = authLogique.supprimerUtilisateur(u);
                        if (erreur != null) {
                            messageErreur.setText(erreur);
                            messageErreur.setVisible(true);
                        } else {
                            messageErreur.setVisible(false);
                            rafraichirTableau();
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnSuppr);
            }
        });

        tableUtilisateurs.getColumns().setAll(List.of(colId, colUser, colRole, colAction));
        tableUtilisateurs.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private HBox creerBarreAjout() {
        TextField userField = new TextField();
        userField.setPromptText("Identifiant agent (ex: agent2)");
        userField.setPrefWidth(240);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Mot de passe");
        passField.setPrefWidth(200);

        MFXButton btnAjouter = new MFXButton("+ Créer Agent");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            String erreur = authLogique.ajouterUtilisateur(
                    userField.getText().trim(),
                    passField.getText()
            );
            if (erreur != null) {
                messageErreur.setText(erreur);
                messageErreur.setVisible(true);
            } else {
                messageErreur.setVisible(false);
                rafraichirTableau();
                userField.clear();
                passField.clear();
            }
        });

        HBox box = new HBox(10, userField, passField, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase();
        var tous = authLogique.getTousLesUtilisateurs();

        if (requete.isEmpty()) {
            tableUtilisateurs.setItems(FXCollections.observableArrayList(tous));
        } else {
            var filtres = tous.stream()
                    .filter(u -> String.valueOf(u.getId()).contains(requete)
                            || (u.getLogin() != null && u.getLogin().toLowerCase().contains(requete)))
                    .collect(Collectors.toList());
            tableUtilisateurs.setItems(FXCollections.observableArrayList(filtres));
        }
    }
}