package Logique;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AuthentificationLogique {

   public AuthentificationLogique(TextField usernameField, PasswordField passwordField,
                               Label statusLabel, MFXButton loginBtn, Runnable onSucces) {

    loginBtn.setOnAction(e -> {
        String user = usernameField.getText().trim();
        String pass = passwordField.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Veuillez remplir tous les champs.");
            statusLabel.setVisible(true);
        } else {
            onSucces.run();
        }
    });
}
}
    

