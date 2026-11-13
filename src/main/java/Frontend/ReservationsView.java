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
import java.util.stream.Collectors;
import javafx.scene.layout.Region;

public class ReservationsView extends VBox {

    private final ReservationLogique reservationLogique = new ReservationLogique();
    private final PassagerLogique passagerLogique = new PassagerLogique();
    private final VoyageLogique voyageLogique = new VoyageLogique();

    private final TableView<Reservation> tableReservations = new TableView<>();
    private final ComboBox<Voyage> comboVoyages = new ComboBox<>();
    private final Label messageErreur = new Label();
    private final TextField champRecherche = Composants.champRecherche("Billet, passager, trajet ou date...");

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
        comboPassagers.setPrefWidth(240);
        comboPassagers.setItems(FXCollections.observableArrayList(passagerLogique.getTousLesPassagers()));

        recherchePassager.textProperty().addListener((obs, ancienTexte, nouveauTexte) -> {
            var filtres = passagerLogique.rechercherPassagers(nouveauTexte);
            comboPassagers.setItems(FXCollections.observableArrayList(filtres));
            if (!filtres.isEmpty()) {
                comboPassagers.getSelectionModel().selectFirst();
                comboPassagers.show();
            }
        });

        // 3. Sélection du voyage et nombre de places
        comboVoyages.setPromptText("Choisir un voyage...");
        comboVoyages.setPrefWidth(310);
        configurerAffichageComboVoyage();
        rafraichirComboVoyages();

        TextField placesField = new TextField("1");
        placesField.setPromptText("Places");
        placesField.setPrefWidth(65);

        MFXButton btnInscrire = new MFXButton("Valider l'inscription");
        btnInscrire.setStyle(Theme.BTN_PRIMAIRE);

        messageErreur.setStyle(Theme.MESSAGE_ERREUR);
        messageErreur.setVisible(false);

        btnInscrire.setOnAction(e -> {
            try {
                int nbPlaces = Integer.parseInt(placesField.getText().trim());
                String erreur = reservationLogique.inscrirePassager(
                        comboPassagers.getValue(),
                        comboVoyages.getValue(),
                        nbPlaces
                );

                if (erreur != null) {
                    messageErreur.setText(erreur);
                    messageErreur.setVisible(true);
                } else {
                    messageErreur.setVisible(false);
                    placesField.setText("1");
                    recherchePassager.clear();
                    rafraichirTableau();
                    rafraichirComboVoyages();
                }
            } catch (NumberFormatException ex) {
                messageErreur.setText("Nombre de places invalide.");
                messageErreur.setVisible(true);
            }
        });

        HBox barreInscription = new HBox(10, recherchePassager, comboPassagers, comboVoyages, placesField, btnInscrire);
        barreInscription.setAlignment(Pos.CENTER_LEFT);

        // 4. Tableau des réservations enregistrées
        configurerTableau();
        rafraichirTableau();
        VBox.setVgrow(tableReservations, Priority.ALWAYS);

        getChildren().addAll(enTete, barreInscription, messageErreur, tableReservations);
    }

    private void configurerAffichageComboVoyage() {
        comboVoyages.setConverter(new StringConverter<>() {
            @Override
            public String toString(Voyage v) {
                if (v == null) return "";
                return v.getId() + " : " + v.getVilleDepart() + " → " + v.getVilleArrivee()
                        + " (" + v.getDate() + " " + v.getHeure() + ") - " + v.getPlacesDisponibles() + " places";
            }

            @Override
            public Voyage fromString(String string) {
                return null;
            }
        });
    }

    private void rafraichirComboVoyages() {
        Voyage selection = comboVoyages.getValue();
        comboVoyages.setItems(FXCollections.observableArrayList(voyageLogique.getTousLesVoyages()));
        comboVoyages.setValue(selection);
    }

    private void configurerTableau() {
        TableColumn<Reservation, String> colId = new TableColumn<>("N° Billet");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Reservation, String> colPassager = new TableColumn<>("Passager");
        colPassager.setCellValueFactory(new PropertyValueFactory<>("nomPassager"));

        TableColumn<Reservation, String> colTrajet = new TableColumn<>("Voyage");
        colTrajet.setCellValueFactory(new PropertyValueFactory<>("trajetInfo"));

        TableColumn<Reservation, Integer> colPlaces = new TableColumn<>("Places");
        colPlaces.setCellValueFactory(new PropertyValueFactory<>("nombrePlaces"));

        TableColumn<Reservation, Double> colMontant = new TableColumn<>("Total (DA)");
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));

        TableColumn<Reservation, String> colDate = new TableColumn<>("Date d'achat");
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateReservation"));

        TableColumn<Reservation, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnAnnuler = Composants.boutonSupprimer("Annuler");
            {
                btnAnnuler.setOnAction(e -> {
                    Reservation r = getTableView().getItems().get(getIndex());
                    if (Composants.confirmerAction("Confirmation", "Voulez-vous vraiment annuler cette réservation ?")) {
                        reservationLogique.annulerReservation(r);
                        rafraichirTableau();
                        rafraichirComboVoyages();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnAnnuler);
            }
        });

        tableReservations.getColumns().addAll(colId, colPassager, colTrajet, colPlaces, colMontant, colDate, colAction);
        tableReservations.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void rafraichirTableau() {
        String requete = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase();
        var toutes = reservationLogique.getToutesLesReservations();

        if (requete.isEmpty()) {
            tableReservations.setItems(FXCollections.observableArrayList(toutes));
        } else {
            var filtrees = toutes.stream()
                    .filter(r -> (r.getId() != null && r.getId().toLowerCase().contains(requete))
                            || (r.getNomPassager() != null && r.getNomPassager().toLowerCase().contains(requete))
                            || (r.getTrajetInfo() != null && r.getTrajetInfo().toLowerCase().contains(requete))
                            || (r.getDateReservation() != null && r.getDateReservation().toLowerCase().contains(requete)))
                    .collect(Collectors.toList());
            tableReservations.setItems(FXCollections.observableArrayList(filtrees));
        }
    }
}