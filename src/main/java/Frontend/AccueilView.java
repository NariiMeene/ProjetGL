package Frontend;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
//import ui.CarteStat;
import ui.Theme;

public class AccueilView extends VBox{

     public AccueilView() {
        super(20);
        setPadding(new Insets(24));

        Label titre = new Label("Accueil");
        titre.setStyle(Theme.TITRE_PAGE);

        getChildren().add(titre);
    }
    
}
