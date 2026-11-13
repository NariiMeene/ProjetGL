package Frontend;
import Logique.AuthentificationLogique;
import Logique.BusLogique;
import Logique.DestinationLogique;
import Logique.VoyageLogique;
import Modeles.Bus;
import Modeles.Destination;
import Modeles.Voyage;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ui.Composants;
import ui.Theme;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.stream.Collectors;

public class VoyageView extends VBox {

    private final VoyageLogique voyageLogique = new VoyageLogique();
    private final BusLogique busLogique = new BusLogique();
    private final DestinationLogique destinationLogique = new DestinationLogique();
    private final TableView<Voyage> tableVoyages = new TableView<>();
    private final TextField champRecherche = Composants.champRecherche("Code, code dest, date, heure ou matricule...");
    private final ComboBox<Bus> busCombo = new ComboBox<>();

    public VoyageView() {
        super(18);
        setPadding(new Insets(24));

        boolean estGerant = AuthentificationLogique.utilisateurConnecte != null
                && ("ADMIN".equalsIgnoreCase(AuthentificationLogique.utilisateurConnecte.getRole())
                || "gerant".equalsIgnoreCase(AuthentificationLogique.utilisateurConnecte.getRole()));

        // 1. En-tête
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

        // 3. Formulaire d'ajout rapide (Gérant / ADMIN uniquement)
        if (estGerant) {
            getChildren().add(creerBarreAjout());
        }
    }

    private void configurerTableau(boolean estGerant) {
        TableColumn<Voyage, Integer> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(new PropertyValueFactory<>("codevoyage"));

        TableColumn<Voyage, String> colCodeDest = new TableColumn<>("Code Dest");
        colCodeDest.setCellValueFactory(new PropertyValueFactory<>("codeDest"));

        TableColumn<Voyage, LocalDate> colDate = new TableColumn<>("Date de départ");
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));

        TableColumn<Voyage, LocalTime> colHeure = new TableColumn<>("Heure");
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heureDepart"));

        TableColumn<Voyage, Integer> colDuree = new TableColumn<>("Durée (h)");
        colDuree.setCellValueFactory(new PropertyValueFactory<>("duree"));

        TableColumn<Voyage, Double> colPrix = new TableColumn<>("Prix (DA)");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        TableColumn<Voyage, Integer> colInscrits = new TableColumn<>("Passagers inscrits");
        colInscrits.setCellValueFactory(new PropertyValueFactory<>("nbpersonneInscrite"));

        TableColumn<Voyage, String> colMatricule = new TableColumn<>("Bus (Matricule)");
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));

        tableVoyages.getColumns().addAll(colCode, colCodeDest, colDate, colHeure, colDuree, colPrix, colInscrits, colMatricule);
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
                            rafraichirBusDisponibles(); // Libère le bus pour un autre voyage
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
        ComboBox<Destination> destCombo = new ComboBox<>(FXCollections.observableArrayList(
                destinationLogique.getToutesLesDestinations()
        ));
        destCombo.setPromptText("Destination");
        destCombo.setPrefWidth(155);

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        datePicker.setPromptText("Date départ");
        datePicker.setPrefWidth(135);

        TextField heureField = new TextField();
        heureField.setPromptText("Heure (HH:mm)");
        heureField.setPrefWidth(115);

        TextField dureeField = new TextField();
        dureeField.setPromptText("Durée (h)");
        dureeField.setPrefWidth(85);

        TextField prixField = new TextField();
        prixField.setPromptText("Prix (DA)");
        prixField.setPrefWidth(95);

        busCombo.setPromptText("Bus disponible");
        busCombo.setPrefWidth(200);
        rafraichirBusDisponibles();

        MFXButton btnAjouter = new MFXButton("+ Ajouter");
        btnAjouter.setStyle(Theme.BTN_PRIMAIRE);
        btnAjouter.setOnAction(e -> {
            try {
                Destination destSelectionnee = destCombo.getValue();
                LocalDate date = datePicker.getValue();
                LocalTime heure = LocalTime.parse(heureField.getText().trim()); // Format "08:30"
                int duree = Integer.parseInt(dureeField.getText().trim());
                double prix = Double.parseDouble(prixField.getText().trim());
                Bus busSelectionne = busCombo.getValue();

                if (destSelectionnee != null && date != null && duree > 0 && prix >= 0 && busSelectionne != null) {
                    if (voyageLogique.ajouterVoyage(date, heure, duree, prix, busSelectionne.getMatricule(),
                            Collections.singletonList(destSelectionnee))) {
                        rafraichirTableau();
                        rafraichirBusDisponibles(); // Retire ce bus de la liste des bus disponibles
                        destCombo.getSelectionModel().clearSelection();
                        heureField.clear();
                        dureeField.clear();
                        prixField.clear();
                        busCombo.getSelectionModel().clearSelection();
                    }
                }
            } catch (DateTimeParseException | NumberFormatException ignored) {
                // Heure (ex: 08:30), durée ou prix invalide
            }
        });

        HBox box = new HBox(8, destCombo, datePicker, heureField, dureeField, prixField, busCombo, btnAjouter);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void rafraichirBusDisponibles() {
        busCombo.setItems(FXCollections.observableArrayList(
                busLogique.getTousLesBus().stream()
                        .filter(b -> "En service".equalsIgnoreCase(b.getEtat()))
                        .filter(b -> !voyageLogique.estBusDejaAffecte(b.getMatricule()))
                        .collect(Collectors.toList())
        ));
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText();
        tableVoyages.setItems(FXCollections.observableArrayList(
                voyageLogique.rechercherVoyages(requete)
        ));
    }
}