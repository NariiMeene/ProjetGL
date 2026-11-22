package Logique;

import DAO.VoyageDAO;
import DAO.busDAO;
import Modeles.Bus;
import Modeles.Voyage;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BusLogique {

    private final busDAO busDAO = new busDAO();
    private final VoyageDAO voyageDAO = new VoyageDAO();

    public List<Bus> getTousLesBus() {
        try {
            return busDAO.lister();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean ajouterBus(Bus nouveau) {
        if (!AuthentificationLogique.estAdminConnecte()) return false; // Droits : administrateur seulement
        if (nouveau == null || nouveau.getMatricule() == null || nouveau.getMatricule().trim().isEmpty()
                || nouveau.getNbplaces() <= 0) {
            return false;
        }
        try {
            for (Bus b : busDAO.lister()) {
                if (b.getMatricule().equalsIgnoreCase(nouveau.getMatricule().trim())) {
                    return false; // Matricule déjà existant
                }
            }
            busDAO.ajouter(nouveau);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Change l'état du bus (retourne null si succès, sinon le message d'erreur)
    public String basculerEtat(Bus bus) {
        if (!AuthentificationLogique.estAdminConnecte()) return "Accès refusé : action réservée à l'administrateur.";
        if (bus == null) return "Aucun bus sélectionné.";
        String ancienEtat = bus.getEtat();
        boolean versMaintenance = "En service".equals(ancienEtat);

        // Règle métier : un bus ne passe pas en maintenance s'il a des voyages à venir
        if (versMaintenance) {
            try {
                long nbAVenir = voyageDAO.lister().stream()
                        .filter(v -> v.getMatricule() != null
                                && v.getMatricule().equalsIgnoreCase(bus.getMatricule())
                                && !voyageEstParti(v))
                        .count();
                if (nbAVenir > 0) {
                    return "Impossible de mettre le bus " + bus.getMatricule()
                            + " en maintenance : il a " + nbAVenir + " voyage(s) à venir.";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return "Impossible de vérifier les voyages de ce bus en base de données.";
            }
        }

        bus.setEtat(versMaintenance ? "Maintenance" : "En service");
        try {
            busDAO.modifier(bus);
            return null; // Succès
        } catch (SQLException e) {
            bus.setEtat(ancienEtat);
            e.printStackTrace();
            return "Impossible de modifier l'état du bus en base de données.";
        }
    }

    // Vrai si la date + heure de départ du voyage sont déjà passées
    private boolean voyageEstParti(Voyage v) {
        if (v == null || v.getDatedepart() == null) return false;
        LocalTime heure = v.getHeuredepart() != null
                ? v.getHeuredepart().toLocalTime()
                : LocalTime.of(8, 0);
        return LocalDateTime.of(v.getDatedepart().toLocalDate(), heure).isBefore(LocalDateTime.now());
    }

    // Supprime un bus (retourne null si succès, sinon le message d'erreur)
    public String supprimerBus(Bus bus) {
        if (!AuthentificationLogique.estAdminConnecte()) return "Accès refusé : action réservée à l'administrateur.";
        if (bus == null) return "Aucun bus sélectionné.";
        try {
            // Règle métier : un bus utilisé par un voyage ne peut pas être supprimé
            // (vérifié ici, sans dépendre des clés étrangères de la base)
            long nbVoyages = voyageDAO.lister().stream()
                    .filter(v -> v.getMatricule() != null
                            && v.getMatricule().equalsIgnoreCase(bus.getMatricule()))
                    .count();
            if (nbVoyages > 0) {
                return "Impossible de supprimer le bus " + bus.getMatricule()
                        + " : il est affecté à " + nbVoyages + " voyage(s).";
            }
            busDAO.supprimer(bus.getMatricule());
            return null; // Succès
        } catch (SQLIntegrityConstraintViolationException e) {
            // Règle métier : un bus utilisé par un voyage ne peut pas être supprimé
            return "Impossible de supprimer le bus " + bus.getMatricule()
                    + " : il est affecté à un ou plusieurs voyages.";
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getErrorCode() == 1451) {
                return "Impossible de supprimer le bus " + bus.getMatricule()
                        + " : il est affecté à un ou plusieurs voyages.";
            }
            return "Impossible de supprimer ce bus en base de données.";
        }
    }
}