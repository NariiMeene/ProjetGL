package Frontend;

import Logique.AuthentificationLogique;
import Modeles.Utilisateur;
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
        
        // Récupération de l'utilisateur connecté
        Utilisateur courant = AuthentificationLogique.utilisateurConnecte;

        Label sousTitre = new Label();
        if (courant != null) {
            sousTitre.setText("Bienvenue, " + courant.getNomComplet() + " (" + courant.getRole() + ")");
        } else {
            sousTitre.setText("Bienvenue sur VoyaBus");
        }
        sousTitre.setStyle("-fx-font-size: 16px; -fx-text-fill: #555555;");

        getChildren().addAll(titre, sousTitre);
    }
    
}
