package Demarrage;

import Frontend.AccueilView;
import Frontend.AuthentificationView;
import Frontend.CadreView;
import atlantafx.base.theme.PrimerDark;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class main extends Application {

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        stage.initStyle(StageStyle.TRANSPARENT);

        stage.setScene(new AuthentificationView().getScene(stage));
       //stage.setScene(new CadreView().creerScene(stage));
        //stage.setScene(new Scene(new AccueilView(), 1100, 650));
        stage.setTitle("VoyageORG");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}