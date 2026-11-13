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

public class DestinationsView extends VBox {

    private final DestinationLogique destinationLogique = new DestinationLogique();
    private final TableView<Destination> tableDestinations = new TableView<>();

    public DestinationsView() {
        super(18);
        setPadding(new Insets(24));

        // 1. Titre
        Label titre = new Label("Gestion des Destinations");
        titre.setStyle(Theme.TITRE_PAGE);

        // 2. Tableau des destinations
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tableDestinations, Priority.ALWAYS);

        // 3. Formulaire d'ajout rapide
        getChildren().addAll(titre, tableDestinations, creerBarreAjout());
    }

    private void configurerTableau() {
        TableColumn<Destination, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Destination, String> colVille = new TableColumn<>("Ville");
        colVille.setCellValueFactory(new PropertyValueFactory<>("ville"));

        TableColumn<Destination, String> colWilaya = new TableColumn<>("Wilaya");
        colWilaya.setCellValueFactory(new PropertyValueFactory<>("wilaya"));

        TableColumn<Destination, String> colGare = new TableColumn<>("Gare Routière");
        colGare.setCellValueFactory(new PropertyValueFactory<>("gareRoutiere"));

        TableColumn<Destination, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(param -> new TableCell<>() {
           private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");
            {
                btnSuppr.setOnAction(e -> {
                    Destination d = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer cette destination ?")) {
                        destinationLogique.supprimerDestination(d);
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

        tableDestinations.getColumns().addAll(colId, colVille, colWilaya, colGare, colAction);
        tableDestinations.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private HBox creerBarreAjout() {
        TextField villeField = new TextField(); villeField.setPromptText("Ville (ex: Annaba)"); villeField.setPrefWidth(160);
        TextField wilayaField = new TextField(); wilayaField.setPromptText("Wilaya (ex: 23 - Annaba)"); wilayaField.setPrefWidth(170);
        TextField gareField = new TextField(); gareField.setPromptText("Gare routière"); gareField.setPrefWidth(230);

        MFXButton btnAjouter = new MFXButton("+ Ajouter Destination");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            if (!villeField.getText().trim().isEmpty() && !wilayaField.getText().trim().isEmpty()) {
                String id = "DST-0" + (destinationLogique.getToutesLesDestinations().size() + 1);
                Destination d = new Destination(
                        id,
                        villeField.getText().trim(),
                        wilayaField.getText().trim(),
                        gareField.getText().trim()
                );
                if (destinationLogique.ajouterDestination(d)) {
                    rafraichirTableau();
                    villeField.clear(); wilayaField.clear(); gareField.clear();
                }
            }
        });

        HBox box = new HBox(10, villeField, wilayaField, gareField, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau() {
        tableDestinations.setItems(FXCollections.observableArrayList(
                destinationLogique.getToutesLesDestinations()
        ));
    }
}