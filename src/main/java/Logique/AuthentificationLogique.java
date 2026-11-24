package Logique;

import DAO.UtilisateurDAO;
import Modeles.Utilisateur;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuthentificationLogique {

    // Compte administrateur unique (hors base de données)
    private static final String ADMIN_LOGIN = "admin";
    private static final String ADMIN_PASS = "admin";

    // Rôles possibles
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_AGENT = "AGENT";

    // Garde en mémoire l'utilisateur actuellement connecté dans toute l'application
    public static Utilisateur utilisateurConnecte = null;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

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

            // 1. Vérification du compte ADMIN unique (en dur, pas en BDD)
            if (ADMIN_LOGIN.equalsIgnoreCase(user) && ADMIN_PASS.equals(pass)) {
                utilisateurConnecte = new Utilisateur(0, ADMIN_LOGIN, ADMIN_PASS, ROLE_ADMIN);
                statusLabel.setVisible(false);
                onSucces.run();
                return;
            }

            // 2. Sinon, vérification des comptes AGENT dans la base de données
            try {
                Utilisateur trouve = utilisateurDAO.authentifier(user, pass);
                if (trouve != null) {
                    utilisateurConnecte = trouve;
                    statusLabel.setVisible(false);
                    onSucces.run();
                } else {
                    statusLabel.setText("Identifiant ou mot de passe incorrect.");
                    statusLabel.setVisible(true);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                statusLabel.setText("Erreur de connexion à la base de données.");
                statusLabel.setVisible(true);
            }
        });
    }

    // --- Méthodes d'administration des comptes AGENTS (réservées à l'ADMIN unique) ---

    public List<Utilisateur> getTousLesUtilisateurs() {
        try {
            return utilisateurDAO.lister();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public String ajouterUtilisateur(String identifiant, String motDePasse) {
        if (!estAdminConnecte()) {
            return "Accès refusé.";
        }
        if (identifiant == null || identifiant.trim().isEmpty() || motDePasse == null || motDePasse.isEmpty()) {
            return "Veuillez remplir tous les champs.";
        }
        String loginPropre = identifiant.trim();
        if (ADMIN_LOGIN.equalsIgnoreCase(loginPropre)) {
            return "Cet identifiant est réservé à l'administrateur unique.";
        }
        try {
            for (Utilisateur u : utilisateurDAO.lister()) {
                if (u.getLogin().equalsIgnoreCase(loginPropre)) {
                    return "Cet identifiant existe déjà.";
                }
            }
            Utilisateur nouvelAgent = new Utilisateur(0, loginPropre, motDePasse, ROLE_AGENT);
            return utilisateurDAO.ajouter(nouvelAgent) != -1 ? null : "Erreur lors de la création du compte.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Erreur base de données : " + e.getMessage();
        }
    }

    public String supprimerUtilisateur(Utilisateur cible) {
        if (!estAdminConnecte() || cible == null) {
            return "Accès refusé.";
        }
        if (ROLE_ADMIN.equalsIgnoreCase(cible.getRole())) {
            return "Le compte administrateur unique ne peut pas être supprimé.";
        }
        try {
            utilisateurDAO.supprimer(cible.getId());
            return null; // Succès
        } catch (SQLException e) {
            e.printStackTrace();
            return "Erreur base de données : " + e.getMessage();
        }
    }

    // Utilisables par les autres classes de logique pour vérifier les droits
    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public static boolean estAdminConnecte() {
        return utilisateurConnecte != null && ROLE_ADMIN.equalsIgnoreCase(utilisateurConnecte.getRole());
    }
}