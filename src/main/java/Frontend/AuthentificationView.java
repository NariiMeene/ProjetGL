
package Frontend;
import ui.Theme;

import atlantafx.base.theme.*;
import io.github.palexdev.materialfx.controls.*;
import io.github.palexdev.materialfx.enums.*;
import javafx.application.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.stage.*;

public class AuthentificationView extends Application {

    public void start(Stage stage){

        //theme atlantaFX
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());

        //carte principale
        BorderPane mainCard = new BorderPane();
        mainCard.setPrefSize(780, 460);
        mainCard.setStyle(Theme.BOUTON_PRIMAIRE);
        
        mainCard.setEffect(new DropShadow(25, Color.rgb(0, 0, 0, 0.75)));


         // =====================================================================
        // PARTIE GAUCHE : Branding / Logo avec effet néon
        // =====================================================================
        VBox leftPane = new VBox(12);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPrefWidth(360);
        leftPane.setPadding(new Insets(40));
        leftPane.setStyle(Theme.BOUTON_SECONDAIRE);

        Label logoLetter = new Label("V");
        logoLetter.setStyle(Theme.BOUTON_TERTIAIRE);

        DropShadow neonGlow = new DropShadow(30, Color.web("#2b8be6"));
        neonGlow.setSpread(0.35);
        logoLetter.setEffect(neonGlow);

        Label brandName = new Label("VoyageORG");
        brandName.setStyle( "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");
        brandName.setEffect(new DropShadow(15, Color.web("#2b8be6")));

        Label subtitle = new Label("Gestion & Administration");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");
        
        leftPane.getChildren().addAll(logoLetter, brandName, subtitle);
        mainCard.setLeft(leftPane);

         // =====================================================================
        // PARTIE DROITE : Barre de contrôle + Formulaire MaterialFX
        // =====================================================================

        VBox rightPane = new VBox(20);
        rightPane.setPadding(new Insets(16, 20, 30, 20));
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        // --- Barre supérieure (Réduire / Fermer) ---
        HBox windowControls = new HBox(8);
        windowControls.setAlignment(Pos.CENTER_RIGHT);

       /*  Button btnMinimize = new Button("—");
        btnMinimize.setStyle(Theme.BOUTON_QUATERNAIRE);
        btnMinimize.setOnAction(e -> stage.setIconified(true));

        Button btnClose = new Button("✕");
        btnClose.setStyle(Theme.BOUTON_QUINAIRE);

        
        btnClose.setOnMouseEntered(e -> btnClose.setStyle(btnClose.getStyle().replace("#e74c3c", "#ff5e4d")));
        btnClose.setOnMouseExited(e -> btnClose.setStyle(btnClose.getStyle().replace("#ff5e4d", "#e74c3c")));
        btnClose.setOnAction(e -> System.exit(0));
        windowControls.getChildren().addAll(btnMinimize, btnClose);*/

        // --- Formulaire centré ---
        VBox formBox = new VBox(18);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(10, 35, 10, 35));
        VBox.setVgrow(formBox, Priority.ALWAYS);

        rightPane.getChildren().addAll(windowControls, formBox);
        mainCard.setCenter(rightPane);



        StackPane root = new StackPane(mainCard);
        root.setPadding(new Insets(25));

        Scene scene = new Scene(root,780,460);
        stage.setScene(scene);
        stage.setTitle("Authentification");
        stage.show();
        
    }

public static void main(String[] args) {
        launch(args);
    }
}