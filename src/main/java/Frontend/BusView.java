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

public class BusView extends VBox {

    private final BusLogique busLogique = new BusLogique();
    private final TableView<Bus> tableBus = new TableView<>();

    public BusView() {
        super(18);
        setPadding(new Insets(24));

        // 1. Titre
        Label titre = new Label("Gestion du Parc de Bus");
        titre.setStyle(Theme.TITRE_PAGE);

        // 2. Tableau des bus
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tableBus, Priority.ALWAYS);

        // 3. Barre d'ajout d'un nouveau bus
        getChildren().addAll(titre, tableBus, creerBarreAjout());
    }

    private void configurerTableau() {
        TableColumn<Bus, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Bus, String> colMatricule = new TableColumn<>("Matricule");
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));

        TableColumn<Bus, String> colModele = new TableColumn<>("Modèle");
        colModele.setCellValueFactory(new PropertyValueFactory<>("modele"));

        TableColumn<Bus, Integer> colCapacite = new TableColumn<>("Capacité");
        colCapacite.setCellValueFactory(new PropertyValueFactory<>("capacite"));

        TableColumn<Bus, String> colEtat = new TableColumn<>("État");
        colEtat.setCellValueFactory(new PropertyValueFactory<>("etat"));

        TableColumn<Bus, Void> colActions = new TableColumn<>("Actions");
        colActions.setCellFactory(param -> new TableCell<>() {
           private final Button btnEtat = Composants.boutonActionTable("Changer état");
            private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");
            private final HBox conteneur = new HBox(8, btnEtat, btnSuppr);

            {
                btnEtat.setOnAction(e -> {
                    Bus b = getTableView().getItems().get(getIndex());
                    busLogique.basculerEtat(b);
                    rafraichirTableau();
                });

                btnSuppr.setOnAction(e -> {
                    Bus b = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer le bus " + b.getMatricule() + " ?")) {
                        busLogique.supprimerBus(b);
                        rafraichirTableau();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : conteneur);
            }
        });

        tableBus.getColumns().addAll(colId, colMatricule, colModele, colCapacite, colEtat, colActions);
        tableBus.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private HBox creerBarreAjout() {
        TextField matField = new TextField(); matField.setPromptText("Matricule (ex: 01234-126-06)"); matField.setPrefWidth(190);
        TextField modField = new TextField(); modField.setPromptText("Modèle (ex: Mercedes)"); modField.setPrefWidth(180);
        TextField capField = new TextField(); capField.setPromptText("Capacité"); capField.setPrefWidth(90);

        ComboBox<String> etatCombo = new ComboBox<>(FXCollections.observableArrayList("En service", "Maintenance"));
        etatCombo.setValue("En service");

        MFXButton btnAjouter = new MFXButton("+ Ajouter Bus");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            try {
                if (!matField.getText().trim().isEmpty() && !modField.getText().trim().isEmpty()) {
                    String id = "BUS-0" + (busLogique.getTousLesBus().size() + 1);
                    Bus b = new Bus(
                            id,
                            matField.getText().trim(),
                            modField.getText().trim(),
                            Integer.parseInt(capField.getText().trim()),
                            etatCombo.getValue()
                    );
                    if (busLogique.ajouterBus(b)) {
                        rafraichirTableau();
                        matField.clear(); modField.clear(); capField.clear();
                    }
                }
            } catch (NumberFormatException ignored) {
                // Capacité invalide
            }
        });

        HBox box = new HBox(10, matField, modField, capField, etatCombo, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau() {
        tableBus.setItems(FXCollections.observableArrayList(busLogique.getTousLesBus()));
        tableBus.refresh();
    }
}