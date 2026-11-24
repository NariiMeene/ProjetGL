package Logique;

import DAO.VoyageDAO;
import DAO.busDAO;
import Modeles.Bus;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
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
        if (!AuthentificationLogique.estAdminConnecte()) return false;
        if (nouveau == null || nouveau.getMatricule() == null || nouveau.getMatricule().trim().isEmpty()
                || nouveau.getNbplaces() <= 0) {
            return false;
        }
        try {
            String matriculePropre = nouveau.getMatricule().trim();
            for (Bus b : busDAO.lister()) {
                if (b.getMatricule().equalsIgnoreCase(matriculePropre)) {
                    return false;
                }
            }
            nouveau.setMatricule(matriculePropre);
            busDAO.ajouter(nouveau);
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Modifie les informations d'un bus existant (retourne null si succès, sinon le message d'erreur)
    public String modifierBus(Bus bus) {
        if (!AuthentificationLogique.estAdminConnecte()) {
            return "Accès refusé : action réservée à l'administrateur.";
        }
        if (bus == null || bus.getMarque() == null || bus.getMarque().trim().isEmpty()
                || bus.getModele() == null || bus.getModele().trim().isEmpty()
                || bus.getNbplaces() <= 0) {
            return "Veuillez renseigner une marque, un modèle et une capacité valide (> 0).";
        }
        try {
            bus.setMarque(bus.getMarque().trim());
            bus.setModele(bus.getModele().trim());
            busDAO.modifier(bus);
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return "Impossible de modifier ce bus en base de données.";
        }
    }

    // Change l'état du bus (retourne null si succès, sinon le message d'erreur)
    public String basculerEtat(Bus bus) {
        if (!AuthentificationLogique.estAdminConnecte()) return "Accès refusé : action réservée à l'administrateur.";
        if (bus == null) return "Aucun bus sélectionné.";
        String ancienEtat = bus.getEtat();
        boolean versMaintenance = "En service".equals(ancienEtat);

        if (versMaintenance) {
            try {
                long nbAVenir = voyageDAO.lister().stream()
                        .filter(v -> v.getMatricule() != null
                                && v.getMatricule().equalsIgnoreCase(bus.getMatricule())
                                && !v.estTermine())
                        .count();
                if (nbAVenir > 0) {
                    return "Impossible de mettre le bus " + bus.getMatricule()
                            + " en maintenance : il a " + nbAVenir + " voyage(s) à venir ou en cours.";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return "Impossible de vérifier les voyages de ce bus en base de données.";
            }
        }

        bus.setEtat(versMaintenance ? "Maintenance" : "En service");
        try {
            busDAO.modifier(bus);
            return null;
        } catch (SQLException e) {
            bus.setEtat(ancienEtat);
            e.printStackTrace();
            return "Impossible de modifier l'état du bus en base de données.";
        }
    }

    // Supprime un bus (retourne null si succès, sinon le message d'erreur)
    public String supprimerBus(Bus bus) {
        if (!AuthentificationLogique.estAdminConnecte()) return "Accès refusé : action réservée à l'administrateur.";
        if (bus == null) return "Aucun bus sélectionné.";
        try {
            long nbVoyages = voyageDAO.lister().stream()
                    .filter(v -> v.getMatricule() != null
                            && v.getMatricule().equalsIgnoreCase(bus.getMatricule()))
                    .count();
            if (nbVoyages > 0) {
                return "Impossible de supprimer le bus " + bus.getMatricule()
                        + " : il est affecté à " + nbVoyages + " voyage(s).";
            }
            busDAO.supprimer(bus.getMatricule());
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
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