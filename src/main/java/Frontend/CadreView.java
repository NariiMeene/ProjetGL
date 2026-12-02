package Frontend;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import ui.Composants;
import ui.Theme;
import javafx.scene.layout.Region;
import ui.BarreFenetre;
import ui.FenetreUtil;

public class CadreView {

    private final BorderPane carte = new BorderPane();

    public Scene creerScene(Stage stage) {
        carte.setPrefSize(1200, 700);
        carte.setStyle(Theme.CARTE);
        carte.setEffect(new DropShadow(25, Color.rgb(0, 0, 0, 0.75)));

        Label logo = new Label("VoyaBus");
        logo.setStyle(Theme.LOGO_NAV);
        HBox haut = new HBox(logo);
        haut.setPadding(new Insets(14, 24, 14, 24));
        carte.setTop(creerNavigation(stage, "Accueil"));

        setContenu(new AccueilView());

        StackPane root = new StackPane(carte);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);

        // Fenêtre redimensionnable depuis ses bords (le déplacement se fait via la barre de navigation)
        stage.setMaximized(false);
        stage.setMinWidth(600);
        stage.setMinHeight(400);
        FenetreUtil.rendreRedimensionnable(stage, scene, root);
        return scene;
    }

    private HBox creerNavigation(Stage stage, String ongletActif) {
        HBox nav = new HBox(6);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPadding(new Insets(14, 24, 14, 24));
        FenetreUtil.rendreDeplacable(nav, stage);

        Label logo = new Label("VoyaBus");
        logo.setStyle(Theme.LOGO_NAV);
        HBox.setMargin(logo, new Insets(20, 30, 0, 0));

        boolean estGerant = Logique.AuthentificationLogique.estAdminConnecte();

        var btnAccueil = Composants.boutonNav("Accueil", "Accueil".equals(ongletActif));
        var btnVoyages = Composants.boutonNav("Voyages", "Voyages".equals(ongletActif));
        var btnBus = Composants.boutonNav("Bus", "Bus".equals(ongletActif));
        var btnClients = Composants.boutonNav("Passagers", "Passagers".equals(ongletActif));
        var btnReservations = Composants.boutonNav("Réservations", "Réservations".equals(ongletActif));
        var btnAdmin = Composants.boutonNav("Administration", "Administration".equals(ongletActif));
        var btnDestinations = Composants.boutonNav("Destinations", "Destinations".equals(ongletActif));
        var btnDeconnexion = Composants.boutonDeconnexion("Déconnexion");

        // Navigation + mise à jour propre de la pilule blanche via Composants.boutonNav
        btnAccueil.setOnAction(e -> {
            carte.setTop(creerNavigation(stage, "Accueil"));
            setContenu(new AccueilView());
        });

        btnVoyages.setOnAction(e -> {
            carte.setTop(creerNavigation(stage, "Voyages"));
            setContenu(new VoyageView());
        });

        btnClients.setOnAction(e -> {
            carte.setTop(creerNavigation(stage, "Passagers"));
            setContenu(new PassagersView());
        });

        btnReservations.setOnAction(e -> {
            carte.setTop(creerNavigation(stage, "Réservations"));
            setContenu(new ReservationsView());
        });

        btnBus.setOnAction(e -> {
            carte.setTop(creerNavigation(stage, "Bus"));
            setContenu(new BusView());
        });

        btnDestinations.setOnAction(e -> {
            carte.setTop(creerNavigation(stage, "Destinations"));
            setContenu(new DestinationsView());
        });

        btnAdmin.setOnAction(e -> {
            carte.setTop(creerNavigation(stage, "Administration"));
            setContenu(new AdministrationView());
        });

        btnDeconnexion.setOnAction(e -> {
            Logique.AuthentificationLogique.utilisateurConnecte = null;
            stage.setScene(new AuthentificationView().getScene(stage));
            stage.sizeToScene();
            stage.centerOnScreen();
        });

        // Masquer les onglets réservés au Gérant si c'est un Agent
        btnBus.setVisible(estGerant);
        btnBus.setManaged(estGerant);
        btnAdmin.setVisible(estGerant);
        btnAdmin.setManaged(estGerant);
        btnDestinations.setVisible(estGerant);
        btnDestinations.setManaged(estGerant);

        // Espace libre dans la barre : toujours au moins 60 px, c'est la zone pour déplacer la fenêtre
        Region espace = new Region();
        espace.setMinWidth(60);
        espace.setCursor(Cursor.MOVE);
        HBox.setHgrow(espace, Priority.ALWAYS);

        nav.getChildren().addAll(
            logo,
            btnAccueil,
            btnVoyages,
            btnBus,
            btnDestinations,
            btnClients,
            btnReservations,
            btnAdmin,
            espace,
            btnDeconnexion,
            new BarreFenetre(stage)
        );
        return nav;
    }




    public void setContenu(Node contenu) {
        // Taille minimale du contenu : en dessous, des barres de défilement apparaissent
        if (contenu instanceof Region) {
            Region r = (Region) contenu;
            r.setMinHeight(520);
            r.setMinWidth(800);
        }
        ScrollPane defilement = new ScrollPane(contenu);
        defilement.setFitToWidth(true);
        defilement.setFitToHeight(true);
        defilement.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        defilement.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        defilement.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        carte.setCenter(defilement);
    }

}