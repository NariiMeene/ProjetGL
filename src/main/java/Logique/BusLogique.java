package Logique;

import DAO.busDAO;
import DAO.VoyageDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import Modeles.Bus;
import Modeles.Voyage;

public class BusLogique {

    private static final Logger LOGGER = Logger.getLogger(BusLogique.class.getName());

    private final busDAO busDAO = new busDAO();
    private final VoyageDAO voyageDAO = new VoyageDAO();

   
    public List<Bus> getTousLesBus() {
        try {
            return busDAO.lister();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de lister les bus", e);
            return new ArrayList<>();
        }
    }

    // Retourne le bus correspondant au matricule, ou null s'il n'existe pas
    public Bus trouverBus(String matricule) {
        if (matricule == null || matricule.trim().isEmpty()) {
            return null;
        }
        try {
            return busDAO.trouver(matricule.trim());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de chercher le bus " + matricule, e);
            return null;
        }
    }

    // Ajoute un bus (retourne null si succès, sinon le message d'erreur)
    public String ajouterBus(Bus nouveau) {
        if (!AuthentificationLogique.estAdminConnecte()) {
            return "Accès refusé : action réservée à l'administrateur.";
        }
        if (nouveau == null || nouveau.getMatricule() == null || nouveau.getMatricule().trim().isEmpty()
                || nouveau.getNbplaces() <= 0) {
            return "Veuillez renseigner un matricule et une capacité valide (> 0).";
        }
        try {
            String matriculePropre = nouveau.getMatricule().trim();
            if (busDAO.existe(matriculePropre)) {
                return "Ce matricule existe déjà.";
            }
            nouveau.setMatricule(matriculePropre);
            busDAO.ajouter(nouveau);
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
            return "Ce matricule existe déjà.";
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible d'ajouter le bus", e);
            return "Impossible d'ajouter ce bus en base de données.";
        }
    }

    // Modifie les informations d'un bus existant (retourne null si succès, sinon le message d'erreur).
    // L'objet bus n'est modifié qu'une fois toutes les validations passées et l'enregistrement réussi.
    public String modifierBus(Bus bus, String marque, String modele, int nbplaces) {
        if (!AuthentificationLogique.estAdminConnecte()) {
            return "Accès refusé : action réservée à l'administrateur.";
        }
        if (bus == null) {
            return "Aucun bus sélectionné.";
        }
        if (marque == null || marque.trim().isEmpty()
                || modele == null || modele.trim().isEmpty()
                || nbplaces <= 0) {
            return "Veuillez renseigner une marque, un modèle et une capacité valide (> 0).";
        }
        try {
            // La nouvelle capacité doit couvrir le voyage le plus rempli (voyages non terminés) de ce bus
            int maxInscrits = voyageDAO.listerParBus(bus.getMatricule()).stream()
                    .filter(v -> !v.estTermine())
                    .mapToInt(Voyage::getNbpersonneInscrite)
                    .max()
                    .orElse(0);
            if (nbplaces < maxInscrits) {
                return "Capacité insuffisante : un voyage de ce bus a déjà " + maxInscrits
                        + " passager(s) inscrit(s).";
            }

            Bus modifie = new Bus(bus.getMatricule(), marque.trim(), modele.trim(), nbplaces, bus.getEtat());
            busDAO.modifier(modifie);

            bus.setMarque(modifie.getMarque());
            bus.setModele(modifie.getModele());
            bus.setNbplaces(modifie.getNbplaces());
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de modifier le bus " + bus.getMatricule(), e);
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
                long nbAVenir = voyageDAO.listerParBus(bus.getMatricule()).stream()
                        .filter(v -> !v.estTermine())
                        .count();
                if (nbAVenir > 0) {
                    return "Impossible de mettre le bus " + bus.getMatricule()
                            + " en maintenance : il a " + nbAVenir + " voyage(s) à venir ou en cours.";
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Impossible de vérifier les voyages du bus " + bus.getMatricule(), e);
                return "Impossible de vérifier les voyages de ce bus en base de données.";
            }
        }

        bus.setEtat(versMaintenance ? "Maintenance" : "En service");
        try {
            busDAO.modifier(bus);
            return null;
        } catch (SQLException e) {
            bus.setEtat(ancienEtat);
            LOGGER.log(Level.SEVERE, "Impossible de modifier l'état du bus " + bus.getMatricule(), e);
            return "Impossible de modifier l'état du bus en base de données.";
        }
    }

    // Supprime un bus (retourne null si succès, sinon le message d'erreur)
    public String supprimerBus(Bus bus) {
        if (!AuthentificationLogique.estAdminConnecte()) return "Accès refusé : action réservée à l'administrateur.";
        if (bus == null) return "Aucun bus sélectionné.";
        try {
            int nbVoyages = voyageDAO.listerParBus(bus.getMatricule()).size();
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
            LOGGER.log(Level.SEVERE, "Impossible de supprimer le bus " + bus.getMatricule(), e);
            if (e.getErrorCode() == 1451) {
                return "Impossible de supprimer le bus " + bus.getMatricule()
                        + " : il est affecté à un ou plusieurs voyages.";
            }
            return "Impossible de supprimer ce bus en base de données.";
        }
    }
}