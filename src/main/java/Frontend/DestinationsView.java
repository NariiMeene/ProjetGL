package Frontend;

import Logique.DestinationLogique;
import Modeles.Destination;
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

public class DestinationsView extends VBox {

    private final DestinationLogique destinationLogique = new DestinationLogique();
    private final TableView<Destination> tableDestinations = new TableView<>();
    private final TextField champRecherche = Composants.champRecherche("Code ou nom de ville...");

    public DestinationsView() {
        super(18);
        setPadding(new Insets(24));

        // 1. En-tête : Titre à gauche + Recherche rapide instantanée à droite
        Label titre = new Label("Gestion des Destinations");
        titre.setStyle(Theme.TITRE_PAGE);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        HBox enTete = new HBox(12, titre, espace, champRecherche);
        enTete.setAlignment(Pos.CENTER_LEFT);

        // 2. Tableau des destinations (Code, Nom de la ville)
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tableDestinations, Priority.ALWAYS);

        // 3. Formulaire d'ajout rapide
        getChildren().addAll(enTete, tableDestinations, creerBarreAjout());
    }

    private void configurerTableau() {
        TableColumn<Destination, Integer> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));

        TableColumn<Destination, String> colNomVille = new TableColumn<>("Nom de la ville");
        colNomVille.setCellValueFactory(new PropertyValueFactory<>("nomVille"));

        TableColumn<Destination, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");

            {
                btnSuppr.setOnAction(e -> {
                    Destination d = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer la destination " + d.getNomVille() + " ?")) {
                        if (destinationLogique.supprimerDestination(d)) {
                            rafraichirTableau();
                        } else {
                            afficherErreur("Impossible de supprimer cette destination (elle est probablement utilisée par un voyage).");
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

        tableDestinations.getColumns().setAll(List.of(colCode, colNomVille, colAction));
        tableDestinations.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private HBox creerBarreAjout() {
        TextField villeField = new TextField();
        villeField.setPromptText("Nom de la ville (ex: Annaba)");
        villeField.setPrefWidth(260);

        MFXButton btnAjouter = new MFXButton("+ Ajouter Destination");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            if (villeField.getText() == null || villeField.getText().trim().isEmpty()) {
                afficherErreur("Veuillez saisir le nom d'une ville.");
                return;
            }
            if (destinationLogique.ajouterDestination(villeField.getText())) {
                rafraichirTableau();
                villeField.clear();
            } else {
                afficherErreur("Cette ville existe déjà ou l'ajout en base a échoué.");
            }
        });

        HBox box = new HBox(10, villeField, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase();
        var toutes = destinationLogique.getToutesLesDestinations();

        if (requete.isEmpty()) {
            tableDestinations.setItems(FXCollections.observableArrayList(toutes));
        } else {
            var filtrees = toutes.stream()
                    .filter(d -> String.valueOf(d.getCode()).contains(requete)
                            || (d.getNomVille() != null && d.getNomVille().toLowerCase().contains(requete)))
                    .collect(Collectors.toList());
            tableDestinations.setItems(FXCollections.observableArrayList(filtrees));
        }
    }

    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}