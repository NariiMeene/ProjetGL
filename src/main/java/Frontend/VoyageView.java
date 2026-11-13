package Frontend;

import Logique.AuthentificationLogique;
import Logique.VoyageLogique;
import Modeles.Voyage;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import ui.Composants;
import ui.Theme;
import javafx.scene.layout.Region;


public class VoyageView extends VBox {

    private final VoyageLogique voyageLogique = new VoyageLogique();
    private final TableView<Voyage> tableVoyages = new TableView<>();
    private final TextField champDepart = Composants.champRecherche("Départ...");
    private final TextField champArrivee = Composants.champRecherche("Arrivée...");

    public VoyageView() {
        super(18);
        setPadding(new Insets(24));

        boolean estGerant = AuthentificationLogique.utilisateurConnecte != null
                && "ADMIN".equals(AuthentificationLogique.utilisateurConnecte.getRole());

        // 1. En-tête : Titre à gauche + Recherche rapide instantanée à droite
        Label titre = new Label(estGerant ? "Gestion des Voyages" : "Consultation des Voyages");
        titre.setStyle(Theme.TITRE_PAGE);

        champDepart.setPrefWidth(190);
        champArrivee.setPrefWidth(190);
        champDepart.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());
        champArrivee.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox enTete = new HBox(12, titre, espace, champDepart, champArrivee);
        enTete.setAlignment(Pos.CENTER_LEFT);

        // 2. Tableau des voyages
        configurerTableau(estGerant);
        rafraichirTableau();
        VBox.setVgrow(tableVoyages, Priority.ALWAYS);

        getChildren().addAll(enTete, tableVoyages);

        // 3. Formulaire d'ajout rapide (visible uniquement pour le Gérant / ADMIN)
        if (estGerant) {
            getChildren().add(creerBarreAjout());
        }
    }

    private void configurerTableau(boolean estGerant) {
        TableColumn<Voyage, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Voyage, String> colDepart = new TableColumn<>("Départ");
        colDepart.setCellValueFactory(new PropertyValueFactory<>("villeDepart"));

        TableColumn<Voyage, String> colArrivee = new TableColumn<>("Arrivée");
        colArrivee.setCellValueFactory(new PropertyValueFactory<>("villeArrivee"));

        TableColumn<Voyage, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<Voyage, String> colHeure = new TableColumn<>("Heure");
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heure"));

        TableColumn<Voyage, Double> colPrix = new TableColumn<>("Prix (DA)");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        TableColumn<Voyage, Integer> colPlaces = new TableColumn<>("Places dispo");
        colPlaces.setCellValueFactory(new PropertyValueFactory<>("placesDisponibles"));

        tableVoyages.getColumns().addAll(colId, colDepart, colArrivee, colDate, colHeure, colPrix, colPlaces);
        tableVoyages.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Colonne Supprimer réservée au Gérant (ADMIN)
        if (estGerant) {
            TableColumn<Voyage, Void> colAction = new TableColumn<>("Action");
            colAction.setCellFactory(param -> new TableCell<>() {
                private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");
                {
                    btnSuppr.setOnAction(e -> {
                        Voyage v = getTableView().getItems().get(getIndex());
                        if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer le voyage " + v.getVilleDepart() + " → " + v.getVilleArrivee() + " ?")) {
                            voyageLogique.supprimerVoyage(v);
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
            tableVoyages.getColumns().add(colAction);
        }
    }

    private HBox creerBarreAjout() {
        TextField idField = new TextField(); idField.setPromptText("ID (ex: VOY-05)"); idField.setPrefWidth(110);
        TextField depField = new TextField(); depField.setPromptText("Départ"); depField.setPrefWidth(130);
        TextField arrField = new TextField(); arrField.setPromptText("Arrivée"); arrField.setPrefWidth(130);
        TextField dateField = new TextField(); dateField.setPromptText("Date (JJ/MM/AAAA)"); dateField.setPrefWidth(140);
        TextField heureField = new TextField(); heureField.setPromptText("Heure (08:00)"); heureField.setPrefWidth(100);
        TextField prixField = new TextField(); prixField.setPromptText("Prix"); prixField.setPrefWidth(90);
        TextField placesField = new TextField(); placesField.setPromptText("Places"); placesField.setPrefWidth(80);

        MFXButton btnAjouter = new MFXButton("+ Ajouter");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            try {
                Voyage v = new Voyage(
                    idField.getText().trim(),
                    depField.getText().trim(),
                    arrField.getText().trim(),
                    dateField.getText().trim(),
                    heureField.getText().trim(),
                    Double.parseDouble(prixField.getText().trim()),
                    Integer.parseInt(placesField.getText().trim())
                );
                if (voyageLogique.ajouterVoyage(v)) {
                    rafraichirTableau();
                    idField.clear(); depField.clear(); arrField.clear();
                    dateField.clear(); heureField.clear(); prixField.clear(); placesField.clear();
                }
            } catch (NumberFormatException ignored) {
                // Prix ou places invalides
            }
        });

        HBox box = new HBox(8, idField, depField, arrField, dateField, heureField, prixField, placesField, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau() {
        String depart = champDepart.getText() == null ? "" : champDepart.getText();
        String arrivee = champArrivee.getText() == null ? "" : champArrivee.getText();
        tableVoyages.setItems(FXCollections.observableArrayList(
                voyageLogique.rechercherVoyages(depart, arrivee)
        ));
    }
}