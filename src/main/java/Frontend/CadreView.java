package Frontend;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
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
        carte.setTop(creerNavigation(stage));

        setContenu(new AccueilView());

        StackPane root = new StackPane(carte);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        return scene;
    }

         private HBox creerNavigation(Stage stage) {
        HBox nav = new HBox(6);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPadding(new Insets(14, 24, 14, 24));

        Label logo = new Label("VoyaBus");
        logo.setStyle(Theme.LOGO_NAV);
        HBox.setMargin(logo,new Insets(20, 200, 0, 0));

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        nav.getChildren().addAll(
            logo,
            Composants.boutonNav("Accueil",true),
            Composants.boutonNav("Voyages",false),
            Composants.boutonNav("Bus",false),
            Composants.boutonNav("Clients",false),
            Composants.boutonNav("Réservations",false),
            Composants.boutonNav("Administration",false),
            espace,
            new BarreFenetre(stage)
        );
        return nav;
    
}

    public void setContenu(Node contenu) {
        carte.setCenter(contenu);
    }
    
}