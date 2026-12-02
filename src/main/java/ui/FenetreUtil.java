package ui;

import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

// Déplacement et redimensionnement d'une fenêtre sans bordure (StageStyle.TRANSPARENT)
public final class FenetreUtil {

    // Épaisseur (en pixels) de la zone de saisie, mesurée depuis le bord de la fenêtre.
    // La scène a une marge transparente de 25 px autour de la carte. Sous Windows, les pixels
    // totalement transparents laissent passer la souris : la zone empiète donc de 6 px sur la carte
    // (25 + 6) pour être sûr de recevoir les événements de souris.
    private static final double BORDURE = 31;

    private FenetreUtil() {
    }

    // Permet de déplacer la fenêtre en faisant glisser "zone" (barre de navigation, carte...)
    public static void rendreDeplacable(Node zone, Stage stage) {
        double[] decalage = new double[2];

        zone.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            decalage[0] = e.getScreenX() - stage.getX();
            decalage[1] = e.getScreenY() - stage.getY();
        });
        zone.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            if (stage.isMaximized() || estControleInteractif(e.getTarget())) {
                return;
            }
            stage.setX(e.getScreenX() - decalage[0]);
            stage.setY(e.getScreenY() - decalage[1]);
        });
    }

    // Permet de redimensionner la fenêtre en tirant sur ses bords et ses coins
    public static void rendreRedimensionnable(Stage stage, Scene scene, Region racine) {
        // Quasi invisible, mais permet à la marge transparente de recevoir les clics de souris
        racine.setStyle("-fx-background-color: rgba(0, 0, 0, 0.01);");

        // [0]=bord gauche, [1]=bord droit, [2]=bord haut, [3]=bord bas
        boolean[] bords = new boolean[4];
        double[] depart = new double[6]; // sourisX, sourisY, x, y, largeur, hauteur

        scene.addEventFilter(MouseEvent.MOUSE_MOVED, e -> {
            if (stage.isMaximized()) {
                scene.setCursor(Cursor.DEFAULT);
                racine.setCursor(Cursor.DEFAULT);
                return;
            }
            calculerBords(e, scene, bords);
            Cursor c = curseur(bords);
            scene.setCursor(c);
            racine.setCursor(c);
        });

        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (stage.isMaximized()) {
                return;
            }
            calculerBords(e, scene, bords);
            depart[0] = e.getScreenX();
            depart[1] = e.getScreenY();
            depart[2] = stage.getX();
            depart[3] = stage.getY();
            depart[4] = stage.getWidth();
            depart[5] = stage.getHeight();
            if (auMoinsUnBord(bords)) {
                e.consume(); // le clic sur un bord ne doit pas atteindre les composants dessous
            }
        });

        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            if (stage.isMaximized() || !auMoinsUnBord(bords)) {
                return;
            }
            double dx = e.getScreenX() - depart[0];
            double dy = e.getScreenY() - depart[1];
            double minL = Math.max(stage.getMinWidth(), 200);
            double minH = Math.max(stage.getMinHeight(), 150);

            if (bords[1]) {
                stage.setWidth(Math.max(minL, depart[4] + dx));
            }
            if (bords[3]) {
                stage.setHeight(Math.max(minH, depart[5] + dy));
            }
            if (bords[0]) {
                double largeur = Math.max(minL, depart[4] - dx);
                stage.setX(depart[2] + depart[4] - largeur);
                stage.setWidth(largeur);
            }
            if (bords[2]) {
                double hauteur = Math.max(minH, depart[5] - dy);
                stage.setY(depart[3] + depart[5] - hauteur);
                stage.setHeight(hauteur);
            }
            e.consume();
        });

        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            if (auMoinsUnBord(bords)) {
                e.consume();
            }
        });
    }

    private static void calculerBords(MouseEvent e, Scene scene, boolean[] bords) {
        bords[0] = e.getSceneX() < BORDURE;
        bords[1] = e.getSceneX() > scene.getWidth() - BORDURE;
        bords[2] = e.getSceneY() < BORDURE;
        bords[3] = e.getSceneY() > scene.getHeight() - BORDURE;
    }

    private static boolean auMoinsUnBord(boolean[] b) {
        return b[0] || b[1] || b[2] || b[3];
    }

    private static Cursor curseur(boolean[] b) {
        if (b[0] && b[2]) return Cursor.NW_RESIZE;
        if (b[1] && b[2]) return Cursor.NE_RESIZE;
        if (b[0] && b[3]) return Cursor.SW_RESIZE;
        if (b[1] && b[3]) return Cursor.SE_RESIZE;
        if (b[0]) return Cursor.W_RESIZE;
        if (b[1]) return Cursor.E_RESIZE;
        if (b[2]) return Cursor.N_RESIZE;
        if (b[3]) return Cursor.S_RESIZE;
        return Cursor.DEFAULT;
    }

    // Évite de déplacer la fenêtre quand on glisse sur un bouton ou un champ de texte
    private static boolean estControleInteractif(Object cible) {
        Node n = (cible instanceof Node) ? (Node) cible : null;
        while (n != null) {
            if (n instanceof ButtonBase || n instanceof TextInputControl) {
                return true;
            }
            n = n.getParent();
        }
        return false;
    }
}