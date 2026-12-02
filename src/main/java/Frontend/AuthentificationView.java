package Frontend;
import ui.Theme;
import ui.BarreFenetre;
import ui.FenetreUtil;
import Logique.AuthentificationLogique;
import io.github.palexdev.materialfx.controls.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.stage.*;

public class AuthentificationView  {

    public Scene getScene(Stage stage){
    
        //carte principale
        BorderPane mainCard = new BorderPane();
        mainCard.setPrefSize(780, 460);
        mainCard.setStyle(Theme.BOUTON_CARTE);
        mainCard.setEffect(new DropShadow(25, Color.rgb(0, 0, 0, 0.75)));

         // =====================================================================
        // PARTIE GAUCHE : Branding / Logo avec effet néon
        // =====================================================================
        VBox leftPane = new VBox(12);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPrefWidth(360);
        leftPane.setPadding(new Insets(40));
        leftPane.setStyle(Theme.BOUTON_MARQUE);

        Label logoLetter = new Label("V");
        logoLetter.setStyle(Theme.BOUTON_LOGO);

        DropShadow neonGlow = new DropShadow(30, Color.web("#2b8be6"));
        neonGlow.setSpread(0.35);
        logoLetter.setEffect(neonGlow);

        Label brandName = new Label("VoyageORG");
        brandName.setStyle(Theme.MARQUE_NOM);
        brandName.setEffect(new DropShadow(15, Color.web("#2b8be6")));

        Label subtitle = new Label("Gestion & Administration");
        subtitle.setStyle(Theme.MARQUE_SOUS_TITRE);
        
        leftPane.getChildren().addAll(logoLetter, brandName, subtitle);
        mainCard.setLeft(leftPane);

         // =====================================================================
        // PARTIE DROITE : Barre de contrôle + Formulaire MaterialFX
        // =====================================================================
        VBox rightPane = new VBox(20);
        rightPane.setPadding(new Insets(16, 20, 30, 20));
        HBox.setHgrow(rightPane, Priority.ALWAYS);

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
        signInTitle.setStyle(Theme.TITRE);

       TextField usernameField = new TextField();
       usernameField.setPromptText("Username");
       usernameField.setStyle(Theme.underline_field);

       PasswordField passwordField = new PasswordField();
       passwordField.setPromptText("Password");
       passwordField.setStyle(Theme.underline_field);

        // Message d'erreur dynamique
        Label statusLabel = new Label();
        statusLabel.setStyle(Theme.MESSAGE_ERREUR);
        statusLabel.setVisible(false);

        // Bouton Login (MaterialFX avec effet d'onde)
        MFXButton loginBtn = new MFXButton("Se connecter");
        loginBtn.setPrefSize(290, 40);
        loginBtn.setStyle(Theme.BTN_PRIMAIRE);
        AuthentificationLogique authLogique = new AuthentificationLogique();

loginBtn.setOnAction(e -> {
    String erreur = authLogique.connecter(usernameField.getText(), passwordField.getText());
    if (erreur == null) {
        statusLabel.setVisible(false);
        stage.setScene(new CadreView().creerScene(stage));
        stage.sizeToScene();
        stage.centerOnScreen();
    } else {
        statusLabel.setText(erreur);
        statusLabel.setVisible(true);
    }
});
        formBox.getChildren().addAll(usersIcon, signInTitle, usernameField, passwordField, statusLabel, loginBtn);

        BarreFenetre windowControls = new BarreFenetre(stage);
        rightPane.getChildren().addAll(windowControls, formBox);
        mainCard.setCenter(rightPane);

        StackPane root = new StackPane(mainCard);
        root.setPadding(new Insets(25));
        
        // 3. Conteneur transparent externe (pour afficher l'ombre portée sans coupure)
        root.setStyle("-fx-background-color: transparent;");


        // Fenêtre de connexion : déplaçable en glissant la carte, taille fixe
        stage.setMaximized(false);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        FenetreUtil.rendreDeplacable(mainCard, stage);

        Scene scene = new Scene(root,780,460);
        //bordure transparante
        scene.setFill(Color.TRANSPARENT);
        return scene;   
    }
}