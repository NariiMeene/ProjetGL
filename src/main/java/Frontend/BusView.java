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
import java.util.stream.Collectors;
import javafx.scene.layout.Region;

public class BusView extends VBox {

    private final BusLogique busLogique = new BusLogique();
    private final TableView<Bus> tableBus = new TableView<>();
    private final TextField champRecherche = Composants.champRecherche("Matricule, modèle ou état...");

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
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase();
        var tous = busLogique.getTousLesBus();

        if (requete.isEmpty()) {
            tableBus.setItems(FXCollections.observableArrayList(tous));
        } else {
            var filtres = tous.stream()
                    .filter(b -> (b.getId() != null && b.getId().toLowerCase().contains(requete))
                            || (b.getMatricule() != null && b.getMatricule().toLowerCase().contains(requete))
                            || (b.getModele() != null && b.getModele().toLowerCase().contains(requete))
                            || (b.getEtat() != null && b.getEtat().toLowerCase().contains(requete)))
                    .collect(Collectors.toList());
            tableBus.setItems(FXCollections.observableArrayList(filtres));
        }
        tableBus.refresh();
    }
}