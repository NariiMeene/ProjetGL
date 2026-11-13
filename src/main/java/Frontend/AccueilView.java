package Frontend;

import Logique.*;
import Modeles.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import ui.Theme;

public class AccueilView extends VBox {

    private final VoyageLogique voyageLogique = new VoyageLogique();
    private final PassagerLogique passagerLogique = new PassagerLogique();
    private final ReservationLogique reservationLogique = new ReservationLogique();
    private final BusLogique busLogique = new BusLogique();

    public AccueilView() {
        super(22);
        setPadding(new Insets(24));

        Utilisateur courant = AuthentificationLogique.utilisateurConnecte;
        boolean estGerant = courant != null && "ADMIN".equals(courant.getRole());

        // 1. En-tête de bienvenue
        Label titre = new Label("Tableau de Bord");
        titre.setStyle(Theme.TITRE_PAGE);

        Label sousTitre = new Label();
        if (courant != null) {
            String libelleRole = estGerant ? "Gérant / Administrateur" : "Agent de Guichet";
            sousTitre.setText("Bienvenue, " + courant.getNomComplet() + "  •  " + libelleRole);
        } else {
            sousTitre.setText("Bienvenue sur VoyaBus");
        }
        sousTitre.setStyle("-fx-font-size: 15px; -fx-text-fill: #94a3b8;");

        VBox entete = new VBox(4, titre, sousTitre);

        // 2. Calcul des statistiques en temps réel
        var voyages = voyageLogique.getTousLesVoyages();
        var passagers = passagerLogique.getTousLesPassagers();
        var reservations = reservationLogique.getToutesLesReservations();
        var busList = busLogique.getTousLesBus();

        int totalPlacesDispo = voyages.stream().mapToInt(Voyage::getPlacesDisponibles).sum();
        int totalBilletsVendus = reservations.stream().mapToInt(Reservation::getNombrePlaces).sum();
        double chiffreAffaires = reservations.stream().mapToDouble(Reservation::getMontantTotal).sum();
        long busEnService = busList.stream().filter(b -> "En service".equals(b.getEtat())).count();

        // 3. Grille des cartes statistiques
        HBox ligneStatsCommunes = new HBox(16,
                creerCarteStat("Voyages programmés", String.valueOf(voyages.size()), "#3b82f6"),
                creerCarteStat("Places disponibles", String.valueOf(totalPlacesDispo), "#10b981"),
                creerCarteStat("Passagers inscrits", String.valueOf(passagers.size()), "#8b5cf6"),
                creerCarteStat("Billets vendus", String.valueOf(totalBilletsVendus), "#f59e0b")
        );

        getChildren().addAll(entete, ligneStatsCommunes);

        // Cartes supplémentaires réservées au Gérant (ADMIN)
        if (estGerant) {
            HBox ligneStatsGerant = new HBox(16,
                    creerCarteStat("Chiffre d'affaires total", String.format("%.0f DA", chiffreAffaires), "#22c55e"),
                    creerCarteStat("Bus en service", busEnService + " / " + busList.size(), "#06b6d4")
            );
            getChildren().add(ligneStatsGerant);
        }

        // 4. Aperçu rapide des prochains voyages
        Label titreApercu = new Label("Prochains départs disponibles");
        titreApercu.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        TableView<Voyage> tableApercu = creerTableauApercu(voyages);
        VBox.setVgrow(tableApercu, Priority.ALWAYS);

        getChildren().addAll(titreApercu, tableApercu);
    }

    private VBox creerCarteStat(String libelle, String valeur, String couleurAccent) {
        VBox carte = new VBox(8);
        carte.setPadding(new Insets(18, 22, 18, 22));
        carte.setPrefWidth(220);
        HBox.setHgrow(carte, Priority.ALWAYS);
        carte.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.05);" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + couleurAccent + ";" +
                "-fx-border-width: 0 0 0 4;" +
                "-fx-border-radius: 12;"
        );

        Label lblTitre = new Label(libelle);
        lblTitre.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");

        Label lblValeur = new Label(valeur);
        lblValeur.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white;");

        carte.getChildren().addAll(lblTitre, lblValeur);
        return carte;
    }

    private TableView<Voyage> creerTableauApercu(java.util.List<Voyage> voyages) {
        TableView<Voyage> table = new TableView<>();

        TableColumn<Voyage, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Voyage, String> colDep = new TableColumn<>("Départ");
        colDep.setCellValueFactory(new PropertyValueFactory<>("villeDepart"));

        TableColumn<Voyage, String> colArr = new TableColumn<>("Arrivée");
        colArr.setCellValueFactory(new PropertyValueFactory<>("villeArrivee"));

        TableColumn<Voyage, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<Voyage, String> colHeure = new TableColumn<>("Heure");
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heure"));

        TableColumn<Voyage, Double> colPrix = new TableColumn<>("Prix (DA)");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        TableColumn<Voyage, Integer> colPlaces = new TableColumn<>("Places dispo");
        colPlaces.setCellValueFactory(new PropertyValueFactory<>("placesDisponibles"));

        table.getColumns().addAll(colId, colDep, colArr, colDate, colHeure, colPrix, colPlaces);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setItems(FXCollections.observableArrayList(voyages));

        return table;
    }
}