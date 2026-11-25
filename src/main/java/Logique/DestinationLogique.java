package Logique;

import DAO.DestinationDAO;
import DAO.VoyageDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import Modeles.Destination;

public class DestinationLogique {

    private static final Logger LOGGER = Logger.getLogger(DestinationLogique.class.getName());

    private final DestinationDAO destinationDAO = new DestinationDAO();
    private final VoyageDAO voyageDAO = new VoyageDAO();

    public List<Destination> getToutesLesDestinations() {
        try {
            return destinationDAO.lister();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de lister les destinations", e);
            return new ArrayList<>();
        }
    }

    // Ajoute une destination (retourne null si succès, sinon le message d'erreur)
    public String ajouterDestination(String nomVille) {
        if (!AuthentificationLogique.estAdminConnecte()) {
            return "Accès refusé : action réservée à l'administrateur.";
        }
        if (nomVille == null || nomVille.trim().isEmpty()) {
            return "Veuillez saisir le nom d'une ville.";
        }
        String villePropre = nomVille.trim();
        try {
            if (destinationDAO.existe(villePropre)) {
                return "Cette ville existe déjà.";
            }
            Destination nouvelle = new Destination(0, villePropre);
            return destinationDAO.ajouter(nouvelle) != -1 ? null : "Erreur lors de l'ajout de la destination.";
        } catch (SQLIntegrityConstraintViolationException e) {
            return "Cette ville existe déjà.";
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible d'ajouter la destination " + villePropre, e);
            return "Impossible d'ajouter cette destination en base de données.";
        }
    }

    // Renomme une destination (retourne null si succès, sinon le message d'erreur).
    // L'objet destination n'est modifié qu'une fois l'enregistrement réussi.
    public String modifierDestination(Destination destination, String nouveauNom) {
        if (!AuthentificationLogique.estAdminConnecte()) {
            return "Accès refusé : action réservée à l'administrateur.";
        }
        if (destination == null) {
            return "Aucune destination sélectionnée.";
        }
        if (nouveauNom == null || nouveauNom.trim().isEmpty()) {
            return "Veuillez saisir le nom d'une ville.";
        }
        String villePropre = nouveauNom.trim();
        try {
            if (destinationDAO.existe(villePropre, destination.getCode())) {
                return "Cette ville existe déjà.";
            }
            Destination modifiee = new Destination(destination.getCode(), villePropre);
            destinationDAO.modifier(modifiee);
            destination.setNomVille(modifiee.getNomVille());
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
            return "Cette ville existe déjà.";
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de modifier la destination " + destination.getNomVille(), e);
            return "Impossible de modifier cette destination en base de données.";
        }
    }

    // Supprime une destination (retourne null si succès, sinon le message d'erreur)
    public String supprimerDestination(Destination destination) {
        if (!AuthentificationLogique.estAdminConnecte()) return "Accès refusé : action réservée à l'administrateur.";
        if (destination == null) return "Aucune destination sélectionnée.";
        try {
            // Règle métier : une destination utilisée par un voyage ne peut pas être supprimée
            int nbVoyages = voyageDAO.compterParDestination(destination.getCode());
            if (nbVoyages > 0) {
                return "Impossible de supprimer la destination " + destination.getNomVille()
                        + " : elle est utilisée par " + nbVoyages + " voyage(s).";
            }
            destinationDAO.supprimer(destination.getCode());
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
            return "Impossible de supprimer la destination " + destination.getNomVille()
                    + " : elle est utilisée par un ou plusieurs voyages.";
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de supprimer la destination " + destination.getNomVille(), e);
            if (e.getErrorCode() == 1451) {
                return "Impossible de supprimer la destination " + destination.getNomVille()
                        + " : elle est utilisée par un ou plusieurs voyages.";
            }
            return "Impossible de supprimer cette destination en base de données.";
        }
    }
}