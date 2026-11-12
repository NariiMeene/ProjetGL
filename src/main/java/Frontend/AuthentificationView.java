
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

        Button btnMinimize = new Button("\u2013");
        btnMinimize.setStyle(Theme.BOUTON_Reduit);
        btnMinimize.setOnAction(e -> stage.setIconified(true));

        // □ : agrandir / restaurer
        Button btnMaximize = new Button("\u25A1");   // □
        btnMaximize.setStyle(Theme.BOUTON_AGRANDIR);
        btnMaximize.setOnAction(e -> {
        boolean max = !stage.isMaximized();
        stage.setMaximized(max);
        btnMaximize.setText(max ? "\u2750" : "\u25A1");   // ❐ quand agrandi, □ sinon
});
        Button btnClose = new Button("\u00D7");
        btnClose.setStyle(Theme.BOUTON_Close);

        
        btnClose.setOnMouseEntered(e -> btnClose.setStyle(btnClose.getStyle().replace("#e74c3c", "#ff5e4d")));
        btnClose.setOnMouseExited(e -> btnClose.setStyle(btnClose.getStyle().replace("#ff5e4d", "#e74c3c")));
        btnClose.setOnAction(e -> System.exit(0));
        windowControls.getChildren().addAll(btnMinimize,btnMaximize,btnClose);

        // --- Formulaire centré ---
        VBox formBox = new VBox(18);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(10, 35, 10, 35));
        VBox.setVgrow(formBox, Priority.ALWAYS);


        // Icône utilisateurs vectorielle (SVG)
        SVGPath usersIcon = new SVGPath();
        usersIcon.setContent("M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z");
        usersIcon.setFill(Color.web("#3482c4"));
        usersIcon.setScaleX(2.2);
        usersIcon.setScaleY(2.2);
        VBox.setMargin(usersIcon, new Insets(0, 0, 10, 0));

        Label signInTitle = new Label("Sign In");
        signInTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #3482c4;");

       TextField usernameField = new TextField();
       usernameField.setPromptText("Username");
       usernameField.setStyle(Theme.underline_field);

       PasswordField passwordField = new PasswordField();
       passwordField.setPromptText("Password");
       passwordField.setStyle(Theme.underline_field);

        // Message d'erreur dynamique
        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #f87171; -fx-font-size: 12px;");
        statusLabel.setVisible(false);

        // Bouton Login (MaterialFX avec effet d'onde)
        MFXButton loginBtn = new MFXButton("Se connecter");
        loginBtn.setPrefSize(290, 40);
        loginBtn.setStyle(
            "-fx-background-color: #2563eb;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );
        loginBtn.setOnAction(e -> {
            String user = usernameField.getText().trim();
            String pass = passwordField.getText();
            if (user.isEmpty() || pass.isEmpty()) {
                statusLabel.setText("Veuillez remplir tous les champs.");
                statusLabel.setVisible(true);
            } else {
                statusLabel.setStyle("-fx-text-fill: #4ade80; -fx-font-size: 12px;");
                statusLabel.setText("Connexion réussie pour " + user + "...");
                statusLabel.setVisible(true);
            }
        });

        Hyperlink createAccountLink = new Hyperlink("Créer un nouveau compte ?");
        createAccountLink.setStyle("-fx-text-fill: #60a5fa; -fx-border-color: transparent; -fx-font-size: 12px;");

        formBox.getChildren().addAll(
            usersIcon, signInTitle, usernameField, passwordField, statusLabel, loginBtn, createAccountLink
        );


        rightPane.getChildren().addAll(windowControls, formBox);
        mainCard.setCenter(rightPane);

        



        StackPane root = new StackPane(mainCard);
        root.setPadding(new Insets(25));

        // 3. Conteneur transparent externe (pour afficher l'ombre portée sans coupure)
        root.setStyle("-fx-background-color: transparent;");


        Scene scene = new Scene(root,780,460);
        //bordure transparante
        scene.setFill(Color.TRANSPARENT);
        stage.initStyle(StageStyle.TRANSPARENT);

        stage.setScene(scene);
        stage.setTitle("Authentification");
        stage.show();
        
    }

public static void main(String[] args) {
        launch(args);
    }
}