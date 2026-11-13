package ui;

import javafx.scene.control.Button;

public class Composants {

    public static Button boutonNav(String texte,boolean actif){
        Button b = new Button(texte);

        if(actif){
        b.setStyle(Theme.NAV_BTN_ACTIF);
        }else{
        b.setStyle(Theme.NAV_BTN);
        b.setOnMouseEntered(e -> b.setStyle(Theme.NAV_BTN_SURVOL));
        b.setOnMouseExited(e -> b.setStyle(Theme.NAV_BTN));
        }
        return b;
    }

    public static Button boutonDeconnexion(String texte) {
        Button b = new Button(texte);
        b.setStyle(Theme.BTN_DECONNEXION);
        b.setOnMouseEntered(e -> b.setStyle(Theme.BTN_DECONNEXION_SURVOL));
        b.setOnMouseExited(e -> b.setStyle(Theme.BTN_DECONNEXION));
        return b;
    }

    public static Button boutonSupprimer(String texte) {
        Button b = new Button(texte);
        b.setStyle(Theme.BTN_DANGER_TABLE);
        b.setOnMouseEntered(e -> b.setStyle(Theme.BTN_DANGER_TABLE_SURVOL));
        b.setOnMouseExited(e -> b.setStyle(Theme.BTN_DANGER_TABLE));
        return b;
    }

    public static Button boutonActionTable(String texte) {
        Button b = new Button(texte);
        b.setStyle(Theme.BTN_ACTION_TABLE);
        b.setOnMouseEntered(e -> b.setStyle(Theme.BTN_ACTION_TABLE_SURVOL));
        b.setOnMouseExited(e -> b.setStyle(Theme.BTN_ACTION_TABLE));
        return b;
    }

    public static boolean confirmerAction(String titre, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.CONFIRMATION
        );
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait()
                .filter(reponse -> reponse == javafx.scene.control.ButtonType.OK)
                .isPresent();
    }
}

