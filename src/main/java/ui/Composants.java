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
}

