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
import java.util.stream.Collectors;

public class AdministrationView extends VBox {

    private final AuthentificationLogique authLogique = new AuthentificationLogique();
    private final TableView<Utilisateur> tableUtilisateurs = new TableView<>();
    private final Label messageErreur = new Label();
    private final TextField champRecherche = Composants.champRecherche("Identifiant, nom ou rôle...");

    public AdministrationView() {
        super(18);
        setPadding(new Insets(24));

        // 1. En-tête : Titre à gauche + Recherche rapide instantanée à droite
        Label titre = new Label("Gestion des Comptes Agents & Gérants");
        titre.setStyle(Theme.TITRE_PAGE);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        HBox enTete = new HBox(12, titre, espace, champRecherche);
        enTete.setAlignment(Pos.CENTER_LEFT);

        // 2. Tableau des comptes
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tableUtilisateurs, Priority.ALWAYS);

        // 3. Formulaire de création d'un compte
        messageErreur.setStyle(Theme.MESSAGE_ERREUR);
        messageErreur.setVisible(false);

        getChildren().addAll(enTete, tableUtilisateurs, messageErreur, creerBarreAjout());
    }

    private void configurerTableau() {
        TableColumn<Utilisateur, String> colUser = new TableColumn<>("Identifiant");
        colUser.setCellValueFactory(new PropertyValueFactory<>("nomUtilisateur"));

        TableColumn<Utilisateur, String> colNom = new TableColumn<>("Nom Complet");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomComplet"));

        TableColumn<Utilisateur, String> colRole = new TableColumn<>("Rôle");
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        TableColumn<Utilisateur, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");
            {
                btnSuppr.setOnAction(e -> {
                    Utilisateur u = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer l'utilisateur " + u.getNomComplet() + " ?")) {
                        if (!authLogique.supprimerUtilisateur(u)) {
                            messageErreur.setText("Impossible de supprimer le compte actuellement connecté.");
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

        tableUtilisateurs.getColumns().addAll(colUser, colNom, colRole, colAction);
        tableUtilisateurs.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private HBox creerBarreAjout() {
        TextField userField = new TextField(); userField.setPromptText("Identifiant (ex: agent2)"); userField.setPrefWidth(170);
        PasswordField passField = new PasswordField(); passField.setPromptText("Mot de passe"); passField.setPrefWidth(150);
        TextField nomField = new TextField(); nomField.setPromptText("Nom complet (ex: Agent Guichet 2)"); nomField.setPrefWidth(220);

        ComboBox<String> roleCombo = new ComboBox<>(FXCollections.observableArrayList("AGENT", "ADMIN"));
        roleCombo.setValue("AGENT");

        MFXButton btnAjouter = new MFXButton("+ Créer Compte");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            String erreur = authLogique.ajouterUtilisateur(
                    userField.getText().trim(),
                    passField.getText(),
                    nomField.getText().trim(),
                    roleCombo.getValue()
            );
            if (erreur != null) {
                messageErreur.setText(erreur);
                messageErreur.setVisible(true);
            } else {
                messageErreur.setVisible(false);
                rafraichirTableau();
                userField.clear(); passField.clear(); nomField.clear();
            }
        });

        HBox box = new HBox(10, userField, passField, nomField, roleCombo, btnAjouter);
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
                    .filter(u -> (u.getNomUtilisateur() != null && u.getNomUtilisateur().toLowerCase().contains(requete))
                            || (u.getNomComplet() != null && u.getNomComplet().toLowerCase().contains(requete))
                            || (u.getRole() != null && u.getRole().toLowerCase().contains(requete)))
                    .collect(Collectors.toList());
            tableUtilisateurs.setItems(FXCollections.observableArrayList(filtres));
        }
    }
}