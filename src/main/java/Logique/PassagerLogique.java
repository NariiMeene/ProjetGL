package Logique;

import DAO.PassagerDAO;
import DAO.ReservationDAO;
import Modeles.Passager;
import Modeles.Reservation;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class PassagerLogique {

    private static final Logger LOGGER = Logger.getLogger(PassagerLogique.class.getName());

    private final PassagerDAO passagerDAO = new PassagerDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    public List<Passager> getTousLesPassagers() {
        try {
            return passagerDAO.lister();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de lister les passagers", e);
            return new ArrayList<>();
        }
    }

    // Ajoute un passager (retourne null si succès, sinon le message d'erreur)
    public String ajouterPassager(String nom, String prenom, String adresse, String telephone) {
        if (!AuthentificationLogique.estConnecte()) return "Accès refusé : vous devez être connecté.";
        if (nom == null || nom.trim().isEmpty() || prenom == null || prenom.trim().isEmpty()) {
            return "Veuillez renseigner au moins le nom et le prénom du passager.";
        }
        String tel = telephone != null ? telephone.trim() : "";

        try {
            // Règle métier : pas de doublon (même nom, même prénom et même téléphone)
            Passager doublon = passagerDAO.trouverDoublon(nom, prenom, tel);
            if (doublon != null) {
                return "Ce passager existe déjà (n° " + doublon.getNum() + ") : "
                        + doublon.getNom() + " " + doublon.getPrenom() + ".";
            }

            Passager nouveau = new Passager(
                    0,
                    nom.trim(),
                    prenom.trim(),
                    adresse != null ? adresse.trim() : "",
                    tel
            );
            if (passagerDAO.ajouter(nouveau) == -1) {
                return "Erreur lors de l'enregistrement du passager en base de données.";
            }
            return null; // Succès
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible d'enregistrer le passager", e);
            return "Erreur lors de l'enregistrement du passager en base de données.";
        }
    }

    // Modifie un passager (retourne null si succès, sinon le message d'erreur).
    // L'objet passager n'est modifié qu'une fois l'enregistrement réussi.
    public String modifierPassager(Passager passager, String nom, String prenom, String adresse, String telephone) {
        if (!AuthentificationLogique.estConnecte()) return "Accès refusé : vous devez être connecté.";
        if (passager == null) return "Aucun passager sélectionné.";
        if (nom == null || nom.trim().isEmpty() || prenom == null || prenom.trim().isEmpty()) {
            return "Veuillez renseigner au moins le nom et le prénom du passager.";
        }
        String tel = telephone != null ? telephone.trim() : "";

        try {
            // Règle métier : pas de doublon avec un AUTRE passager (même nom, même prénom et même téléphone)
            Passager doublon = passagerDAO.trouverDoublon(nom, prenom, tel, passager.getNum());
            if (doublon != null) {
                return "Un autre passager identique existe déjà (n° " + doublon.getNum() + ") : "
                        + doublon.getNom() + " " + doublon.getPrenom() + ".";
            }

            Passager modifie = new Passager(
                    passager.getNum(),
                    nom.trim(),
                    prenom.trim(),
                    adresse != null ? adresse.trim() : "",
                    tel
            );
            passagerDAO.modifier(modifie);

            passager.setNom(modifie.getNom());
            passager.setPrenom(modifie.getPrenom());
            passager.setAdresse(modifie.getAdresse());
            passager.setTelephone(modifie.getTelephone());
            return null; // Succès
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de modifier le passager " + passager.getNum(), e);
            return "Impossible de modifier ce passager en base de données.";
        }
    }

    // Supprime un passager (retourne null si succès, sinon le message d'erreur)
    public String supprimerPassager(Passager passager) {
        if (!AuthentificationLogique.estConnecte()) return "Accès refusé : vous devez être connecté.";
        if (passager == null) return "Aucun passager sélectionné.";
        try {
            // Règle métier : un passager qui a des réservations ne peut pas être supprimé.
            // - voyages à venir / en cours : il faut d'abord annuler ces réservations ;
            // - voyages terminés : on conserve l'historique intact.
            long aVenir = 0;
            long passees = 0;
            for (Reservation r : reservationDAO.listerParPassager(passager.getNum())) {
                if (r.getVoyage() == null || !r.getVoyage().estTermine()) {
                    aVenir++;
                } else {
                    passees++;
                }
            }
            if (aVenir > 0) {
                return "Impossible de supprimer ce passager : il a " + aVenir
                        + " réservation(s) sur des voyages à venir ou en cours. Annulez-les d'abord.";
            }
            if (passees > 0) {
                return "Impossible de supprimer ce passager : il a " + passees
                        + " réservation(s) sur des voyages terminés (historique conservé).";
            }
            passagerDAO.supprimer(passager.getNum());
            return null; // Succès
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de supprimer le passager", e);
            return "Impossible de supprimer ce passager en base de données.";
        }
    }

    public List<Passager> rechercherPassagers(String requete) {
        List<Passager> tous = getTousLesPassagers();
        if (requete == null || requete.trim().isEmpty()) {
            return tous;
        }
        String r = requete.trim().toLowerCase();
        return tous.stream()
                .filter(p -> String.valueOf(p.getNum()).contains(r)
                        || (p.getNom() != null && p.getNom().toLowerCase().contains(r))
                        || (p.getPrenom() != null && p.getPrenom().toLowerCase().contains(r))
                        || (p.getAdresse() != null && p.getAdresse().toLowerCase().contains(r))
                        || (p.getTelephone() != null && p.getTelephone().toLowerCase().contains(r)))
                .collect(Collectors.toList());
    }
}