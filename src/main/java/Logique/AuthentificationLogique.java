package Logique;

import Modeles.Utilisateur;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;

public class AuthentificationLogique {

    // Garde en mémoire l'utilisateur actuellement connecté dans toute l'application
    public static Utilisateur utilisateurConnecte = null;

    // Liste partagée en mémoire (permet aux nouveaux comptes créés de se connecter immédiatement)
    private static List<Utilisateur> utilisateurs = new ArrayList<>();

    static {
        utilisateurs.add(new Utilisateur("agent", "1234", "Agent Guichet 1", "AGENT"));
        utilisateurs.add(new Utilisateur("admin", "admin", "Administrateur VoyaBus", "ADMIN"));
    }

    // Constructeur sans paramètre pour l'écran Administration
    public AuthentificationLogique() {
    }

    // Constructeur pour l'écran de Connexion
    public AuthentificationLogique(TextField usernameField, PasswordField passwordField,
                                   Label statusLabel, MFXButton loginBtn, Runnable onSucces) {

        loginBtn.setOnAction(e -> {
            String user = usernameField.getText().trim();
            String pass = passwordField.getText();

            if (user.isEmpty() || pass.isEmpty()) {
                statusLabel.setText("Veuillez remplir tous les champs.");
                statusLabel.setVisible(true);
                return;
            }

            Utilisateur trouve = verifierIdentifiants(user, pass);

            if (trouve != null) {
                utilisateurConnecte = trouve;
                statusLabel.setVisible(false);
                onSucces.run();
            } else {
                statusLabel.setText("Identifiant ou mot de passe incorrect.");
                statusLabel.setVisible(true);
            }
        });
    }

    private Utilisateur verifierIdentifiants(String user, String pass) {
        for (Utilisateur u : utilisateurs) {
            if (u.getNomUtilisateur().equals(user) && u.getMotDePasse().equals(pass)) {
                return u;
            }
        }
        return null;
    }

    // --- Méthodes d'administration des comptes (réservées au Gérant / ADMIN) ---

    public List<Utilisateur> getTousLesUtilisateurs() {
        return utilisateurs;
    }

    public String ajouterUtilisateur(String identifiant, String motDePasse, String nomComplet, String role) {
        if (!estGerant()) {
            return "Accès refusé.";
        }
        if (identifiant.isEmpty() || motDePasse.isEmpty() || nomComplet.isEmpty()) {
            return "Veuillez remplir tous les champs.";
        }
        for (Utilisateur u : utilisateurs) {
            if (u.getNomUtilisateur().equalsIgnoreCase(identifiant)) {
                return "Cet identifiant existe déjà.";
            }
        }
        utilisateurs.add(new Utilisateur(identifiant, motDePasse, nomComplet, role));
        return null; // Succès
    }

    public boolean supprimerUtilisateur(Utilisateur cible) {
        if (!estGerant() || cible == null) {
            return false;
        }
        // Empêche le gérant de supprimer son propre compte connecté
        if (cible.getNomUtilisateur().equals(utilisateurConnecte.getNomUtilisateur())) {
            return false;
        }
        return utilisateurs.remove(cible);
    }

    private boolean estGerant() {
        return utilisateurConnecte != null && "ADMIN".equals(utilisateurConnecte.getRole());
    }
}
    

