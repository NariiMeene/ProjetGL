package Logique;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AuthentificationLogique {

    public AuthentificationLogique(TextField usernameField, PasswordField passwordField,
                                   Label statusLabel, MFXButton loginBtn) {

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
    }
}
    

