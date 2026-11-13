package Demarrage;


import Frontend.AuthentificationView;
import atlantafx.base.theme.PrimerDark;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class main extends Application {

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        stage.initStyle(StageStyle.TRANSPARENT);

        stage.setScene(new AuthentificationView().getScene(stage));
        stage.setTitle("VoyageORG");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}