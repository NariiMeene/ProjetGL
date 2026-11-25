package Frontend;

import Logique.PassagerLogique;
import Logique.ReservationLogique;
import Logique.VoyageLogique;
import Modeles.Passager;
import Modeles.Reservation;
import Modeles.Voyage;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import ui.Composants;
import ui.Theme;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ReservationsView extends VBox {

    private final ReservationLogique reservationLogique = new ReservationLogique();
    private final PassagerLogique passagerLogique = new PassagerLogique();
    private final VoyageLogique voyageLogique = new VoyageLogique();

    private final TableView<Reservation> tableReservations = new TableView<>();
    private final ComboBox<Voyage> comboVoyages = new ComboBox<>();
    private final Label messageErreur = new Label();
    private final TextField champRecherche = Composants.champRecherche("N° passager, nom, tél, code voyage ou bus...");

    public ReservationsView() {
        super(18);
        setPadding(new Insets(24));

        // 1. En-tête : Titre à gauche + Recherche rapide sur les réservations à droite
        Label titre = new Label("Inscription à un Voyage & Réservations");
        titre.setStyle(Theme.TITRE_PAGE);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rafraichirTableau());

        HBox enTete = new HBox(12, titre, espace, champRecherche);
        enTete.setAlignment(Pos.CENTER_LEFT);

        // 2. Recherche en direct + sélection du passager pour nouvelle inscription
        TextField recherchePassager = new TextField();
        recherchePassager.setPromptText("Chercher passager (nom / tél)...");
        recherchePassager.setPrefWidth(210);
        recherchePassager.setStyle(Theme.underline_field);

        ComboBox<Passager> comboPassagers = new ComboBox<>();
        comboPassagers.setPromptText("Sélectionner le passager...");
        comboPassagers.setPrefWidth(250);
        comboPassagers.setItems(FXCollections.observableArrayList(passagerLogique.getTousLesPassagers()));

        recherchePassager.textProperty().addListener((obs, ancienTexte, nouveauTexte) -> {
            var filtres = passagerLogique.rechercherPassagers(nouveauTexte);
            comboPassagers.setItems(FXCollections.observableArrayList(filtres));
            comboPassagers.getSelectionModel().clearSelection();
        });

        // 3. Sélection du voyage (1 ligne dans Effectuer = 1 passager inscrit)
        comboVoyages.setPromptText("Choisir un voyage...");
        comboVoyages.setPrefWidth(340);
        configurerAffichageComboVoyage();
        rafraichirComboVoyages();

        MFXButton btnInscrire = new MFXButton("Valider l'inscription");
        btnInscrire.setStyle(Theme.BTN_PRIMAIRE);

        messageErreur.setStyle(Theme.MESSAGE_ERREUR);
        messageErreur.setVisible(false);

        btnInscrire.setOnAction(e -> {
            String erreur = reservationLogique.inscrirePassager(
                    comboPassagers.getValue(),
                    comboVoyages.getValue()
            );

            if (erreur != null) {
                messageErreur.setText(erreur);
                messageErreur.setVisible(true);
            } else {
                messageErreur.setVisible(false);
                recherchePassager.clear();
                rafraichirTableau();
                rafraichirComboVoyages();
            }
        });

        HBox barreInscription = new HBox(10, recherchePassager, comboPassagers, comboVoyages, btnInscrire);
        barreInscription.setAlignment(Pos.CENTER_LEFT);

        // 4. Tableau des réservations enregistrées (jointure Effectuer <-> Passager <-> Voyage)
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tableReservations, Priority.ALWAYS);

        getChildren().addAll(enTete, barreInscription, messageErreur, tableReservations);
    }

    private void configurerAffichageComboVoyage() {
        comboVoyages.setConverter(convertisseurVoyage());
    }

    // Texte affiché pour un voyage dans les listes déroulantes
    private StringConverter<Voyage> convertisseurVoyage() {
        return new StringConverter<>() {
            @Override
            public String toString(Voyage v) {
                if (v == null) return "";
                return "Voyage #" + v.getCodevoyage() + " | Départ : " + v.getDateDepart() + " " + v.getHeureDepart()
                        + " | Bus : " + v.getMatricule() + " (" + v.calculerPlaceDisponible() + " places restantes - " + v.getPrix() + " DA)";
            }

            @Override
            public Voyage fromString(String string) {
                return null;
            }
        };
    }

    private void rafraichirComboVoyages() {
        Voyage selection = comboVoyages.getValue();
        int codeSelection = selection != null ? selection.getCodevoyage() : -1;

        List<Voyage> voyages = voyageLogique.getVoyagesDisponibles();
        comboVoyages.setItems(FXCollections.observableArrayList(voyages));

        if (codeSelection != -1) {
            voyages.stream()
                    .filter(v -> v.getCodevoyage() == codeSelection)
                    .findFirst()
                    .ifPresent(comboVoyages::setValue);
        }
    }

    private void configurerTableau() {
        TableColumn<Reservation, Integer> colNumPassager = new TableColumn<>("N° Passager");
        colNumPassager.setCellValueFactory(new PropertyValueFactory<>("numPassager"));

        TableColumn<Reservation, String> colPassager = new TableColumn<>("Passager");
        colPassager.setCellValueFactory(new PropertyValueFactory<>("nomPassager"));

        TableColumn<Reservation, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephonePassager"));

        TableColumn<Reservation, Integer> colCodeVoyage = new TableColumn<>("Code Voyage");
        colCodeVoyage.setCellValueFactory(new PropertyValueFactory<>("codeVoyage"));

        TableColumn<Reservation, LocalDate> colDate = new TableColumn<>("Date de départ");
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));

        TableColumn<Reservation, String> colBus = new TableColumn<>("Bus (Matricule)");
        colBus.setCellValueFactory(new PropertyValueFactory<>("matriculeBus"));

        TableColumn<Reservation, Double> colPrix = new TableColumn<>("Prix (DA)");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixVoyage"));

        TableColumn<Reservation, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnModifier = Composants.boutonActionTable("Modifier");
            private final Button btnAnnuler = Composants.boutonSupprimer("Annuler");
            private final HBox conteneur = new HBox(8, btnModifier, btnAnnuler);

            {
                btnModifier.setOnAction(e -> {
                    Reservation r = getTableView().getItems().get(getIndex());
                    ouvrirDialogueModification(r);
                });

                btnAnnuler.setOnAction(e -> {
                    Reservation r = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment annuler l'inscription de " + r.getNomPassager() + " sur le voyage #" + r.getCodeVoyage() + " ?")) {
                        String erreur = reservationLogique.annulerReservation(r);
                        if (erreur == null) {
                            rafraichirTableau();
                            rafraichirComboVoyages();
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

        tableReservations.getColumns().setAll(List.of(colNumPassager, colPassager, colTel, colCodeVoyage, colDate, colBus, colPrix, colAction));
        tableReservations.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText();
        tableReservations.setItems(FXCollections.observableArrayList(
                reservationLogique.rechercherReservations(requete)
        ));
    }

    private void ouvrirDialogueModification(Reservation reservation) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier la réservation");
        dialog.setHeaderText("Changer le voyage de " + reservation.getNomPassager()
                + " (actuellement : voyage #" + reservation.getCodeVoyage() + ")");

        ButtonType btnEnregistrer = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnEnregistrer, ButtonType.CANCEL);

        ComboBox<Voyage> comboNouveau = new ComboBox<>();
        comboNouveau.setConverter(convertisseurVoyage());
        comboNouveau.setPrefWidth(430);
        comboNouveau.setPromptText("Choisir le nouveau voyage...");
        comboNouveau.setItems(FXCollections.observableArrayList(
                voyageLogique.getVoyagesDisponibles().stream()
                        .filter(v -> v.getCodevoyage() != reservation.getCodeVoyage())
                        .collect(Collectors.toList())));

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(16));
        grille.addRow(0, new Label("Nouveau voyage :"), comboNouveau);

        dialog.getDialogPane().setContent(grille);

        dialog.showAndWait().ifPresent(reponse -> {
            if (reponse == btnEnregistrer) {
                String erreur = reservationLogique.modifierReservation(reservation, comboNouveau.getValue());
                if (erreur != null) {
                    afficherErreur(erreur);
                }
                rafraichirTableau();
                rafraichirComboVoyages();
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