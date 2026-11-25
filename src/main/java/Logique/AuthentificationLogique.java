package Logique;

import DAO.UtilisateurDAO;
import Modeles.Utilisateur;
import util.ChiffrementAES;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AuthentificationLogique {

    private static final Logger LOGGER = Logger.getLogger(AuthentificationLogique.class.getName());

    private static final String ADMIN_LOGIN = "admin";
    private static final String ADMIN_PASS = "admin";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_AGENT = "AGENT";

    public static Utilisateur utilisateurConnecte = null;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public AuthentificationLogique() {
    }

    // Retourne null si la connexion réussit, sinon le message d'erreur à afficher
    public String connecter(String identifiant, String motDePasse) {
        String user = (identifiant != null) ? identifiant.trim() : "";
        String pass = (motDePasse != null) ? motDePasse : "";

        if (user.isEmpty() || pass.isEmpty()) {
            return "Veuillez remplir tous les champs.";
        }

        // 1. Vérification du compte ADMIN unique
        if (ADMIN_LOGIN.equalsIgnoreCase(user) && ADMIN_PASS.equals(pass)) {
            utilisateurConnecte = new Utilisateur(0, ADMIN_LOGIN, ADMIN_PASS, ROLE_ADMIN);
            return null; // Succès
        }

        // 2. Vérification des comptes AGENT en base de données (mot de passe chiffré en AES)
        try {
            String passChiffre = ChiffrementAES.chiffrer(pass);
            Utilisateur trouve = utilisateurDAO.authentifier(user, passChiffre);

            if (trouve != null) {
                utilisateurConnecte = trouve;
                return null; // Succès
            }
            return "Identifiant ou mot de passe incorrect.";
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la connexion", ex);
            return "Erreur de connexion à la base de données.";
        }
    }

    // --- Méthodes d'administration des comptes AGENTS (réservées à l'ADMIN unique) ---

    public List<Utilisateur> getTousLesUtilisateurs() {
        try {
            return utilisateurDAO.lister();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de lister les utilisateurs", e);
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
            if (utilisateurDAO.existeLogin(loginPropre, 0)) {
                return "Cet identifiant existe déjà.";
            }
            String passChiffre = ChiffrementAES.chiffrer(motDePasse);
            Utilisateur nouvelAgent = new Utilisateur(0, loginPropre, passChiffre, ROLE_AGENT);
            return utilisateurDAO.ajouter(nouvelAgent) != -1 ? null : "Erreur lors de la création du compte.";
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur base de données (comptes agents)", e);
            return "Erreur base de données : l'opération a échoué.";
        }
    }

    public String modifierUtilisateur(Utilisateur cible, String nouveauLogin, String nouveauMotDePasse) {
        if (!estAdminConnecte() || cible == null) {
            return "Accès refusé.";
        }
        if (ROLE_ADMIN.equalsIgnoreCase(cible.getRole())) {
            return "Le compte administrateur unique ne peut pas être modifié.";
        }
        if (nouveauLogin == null || nouveauLogin.trim().isEmpty()) {
            return "Veuillez saisir un identifiant valide.";
        }
        String loginPropre = nouveauLogin.trim();
        if (ADMIN_LOGIN.equalsIgnoreCase(loginPropre)) {
            return "Cet identifiant est réservé à l'administrateur unique.";
        }
        try {
            if (utilisateurDAO.existeLogin(loginPropre, cible.getId())) {
                return "Cet identifiant existe déjà.";
            }
            // On travaille sur une copie : l'objet affiché n'est modifié qu'après l'enregistrement réussi
            String motDePasseFinal = (nouveauMotDePasse != null && !nouveauMotDePasse.isEmpty())
                    ? ChiffrementAES.chiffrer(nouveauMotDePasse)
                    : cible.getMotDePasse();
            Utilisateur modifie = new Utilisateur(cible.getId(), loginPropre, motDePasseFinal, cible.getRole());
            utilisateurDAO.modifier(modifie);

            cible.setLogin(modifie.getLogin());
            cible.setMotDePasse(modifie.getMotDePasse());
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur base de données (comptes agents)", e);
            return "Erreur base de données : l'opération a échoué.";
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
            LOGGER.log(Level.SEVERE, "Erreur base de données (comptes agents)", e);
            return "Erreur base de données : l'opération a échoué.";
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