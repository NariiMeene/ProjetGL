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
import java.time.LocalDate;
import Modeles.Bus;
import java.util.stream.Collectors;
import Logique.BusLogique;




public class VoyageView extends VBox {

    private final VoyageLogique voyageLogique = new VoyageLogique();
    private final BusLogique busLogique = new BusLogique();
    private final TableView<Voyage> tableVoyages = new TableView<>();
    private final TextField champRecherche = Composants.champRecherche("Code, date ou matricule bus...");

    public VoyageView() {
        super(18);
        setPadding(new Insets(24));

        boolean estGerant = AuthentificationLogique.utilisateurConnecte != null
                && ("ADMIN".equalsIgnoreCase(AuthentificationLogique.utilisateurConnecte.getRole())
                || "gerant".equalsIgnoreCase(AuthentificationLogique.utilisateurConnecte.getRole()));

        // 1. En-tête : Titre à gauche + Recherche rapide instantanée à droite
        Label titre = new Label(estGerant ? "Gestion des Voyages" : "Consultation des Voyages");
        titre.setStyle(Theme.TITRE_PAGE);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox enTete = new HBox(12, titre, espace, champRecherche);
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
        TableColumn<Voyage, Integer> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(new PropertyValueFactory<>("codevoyage"));

        TableColumn<Voyage, LocalDate> colDate = new TableColumn<>("Date de départ");
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));

        TableColumn<Voyage, Integer> colDuree = new TableColumn<>("Durée (h)");
        colDuree.setCellValueFactory(new PropertyValueFactory<>("duree"));

        TableColumn<Voyage, Double> colPrix = new TableColumn<>("Prix (DA)");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        TableColumn<Voyage, Integer> colInscrits = new TableColumn<>("Passagers inscrits");
        colInscrits.setCellValueFactory(new PropertyValueFactory<>("nbpersonneInscrite"));

        TableColumn<Voyage, String> colMatricule = new TableColumn<>("Bus (Matricule)");
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));

        tableVoyages.getColumns().addAll(colCode, colDate, colDuree, colPrix, colInscrits, colMatricule);
        tableVoyages.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Colonne Supprimer réservée au Gérant (ADMIN)
        if (estGerant) {
            TableColumn<Voyage, Void> colAction = new TableColumn<>("Action");
            colAction.setCellFactory(param -> new TableCell<>() {
                private final Button btnSuppr = Composants.boutonSupprimer("Supprimer");

                {
                    btnSuppr.setOnAction(e -> {
                        Voyage v = getTableView().getItems().get(getIndex());
                        if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment supprimer le voyage #" + v.getCodevoyage() + " ?")) {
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
        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        datePicker.setPromptText("Date de départ");
        datePicker.setPrefWidth(150);

        TextField dureeField = new TextField();
        dureeField.setPromptText("Durée (h)");
        dureeField.setPrefWidth(100);

        TextField prixField = new TextField();
        prixField.setPromptText("Prix (DA)");
        prixField.setPrefWidth(110);

        ComboBox<Bus> busCombo = new ComboBox<>(FXCollections.observableArrayList(
                busLogique.getTousLesBus().stream()
                        .filter(b -> "En service".equalsIgnoreCase(b.getEtat()))
                        .collect(Collectors.toList())
        ));
        busCombo.setPromptText("Choisir un bus en service");
        busCombo.setPrefWidth(240);

        MFXButton btnAjouter = new MFXButton("+ Ajouter");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            try {
                LocalDate date = datePicker.getValue();
                int duree = Integer.parseInt(dureeField.getText().trim());
                double prix = Double.parseDouble(prixField.getText().trim());
                Bus busSelectionne = busCombo.getValue();

                if (date != null && duree > 0 && prix >= 0 && busSelectionne != null) {
                    if (voyageLogique.ajouterVoyage(date, duree, prix, busSelectionne.getMatricule())) {
                        rafraichirTableau();
                        dureeField.clear();
                        prixField.clear();
                        busCombo.getSelectionModel().clearSelection();
                    }
                }
            } catch (NumberFormatException ignored) {
                // Durée ou prix invalide
            }
        });

        HBox box = new HBox(10, datePicker, dureeField, prixField, busCombo, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText();
        tableVoyages.setItems(FXCollections.observableArrayList(
                voyageLogique.rechercherVoyages(requete)
        ));
    }
}