package ui;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;

public class BarreFenetre extends HBox {

    public BarreFenetre(Stage stage) {
        super(8);
        setAlignment(Pos.CENTER_RIGHT);

        Button btnReduire = new Button("\u2013");
        btnReduire.setStyle(Theme.BOUTON_REDUIRE);
        btnReduire.setOnAction(e -> stage.setIconified(true));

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
        btnClose.setOnAction(e -> Platform.exit());
    
        getChildren().addAll(btnReduire, btnMaximize, btnClose);

        // Déplacement de la fenêtre
        double[] decalage = new double[2];

        setOnMousePressed(e -> {
        decalage[0] = e.getSceneX();
        decalage[1] = e.getSceneY();
    });
        setOnMouseDragged(e -> {
        stage.setX(e.getScreenX() - decalage[0]);
        stage.setY(e.getScreenY() - decalage[1]);
    });

    setOpacity(0);
    setOnMouseEntered(e -> setOpacity(1));
    setOnMouseExited(e -> setOpacity(0));

    }
}
