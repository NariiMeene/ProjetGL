package Logique;

import DAO.DestinationDAO;
import DAO.VoyageDAO;
import Modeles.Destination;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class DestinationLogique {

    private final DestinationDAO destinationDAO = new DestinationDAO();
    private final VoyageDAO voyageDAO = new VoyageDAO();

    public List<Destination> getToutesLesDestinations() {
        try {
            return destinationDAO.lister();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean ajouterDestination(String nomVille) {
        if (!AuthentificationLogique.estAdminConnecte()) return false; // Droits : administrateur seulement
        if (nomVille == null || nomVille.trim().isEmpty()) {
            return false;
        }
        String villePropre = nomVille.trim();
        try {
            for (Destination d : destinationDAO.lister()) {
                if (d.getNomVille().equalsIgnoreCase(villePropre)) {
                    return false; // Évite les doublons de ville
                }
            }
            Destination nouvelle = new Destination(0, villePropre);
            return destinationDAO.ajouter(nouvelle) != -1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false; // La base de données a bloqué le doublon simultané
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Supprime une destination (retourne null si succès, sinon le message d'erreur)
    public String supprimerDestination(Destination destination) {
        if (!AuthentificationLogique.estAdminConnecte()) return "Accès refusé : action réservée à l'administrateur.";
        if (destination == null) return "Aucune destination sélectionnée.";
        try {
            // Règle métier : une destination utilisée par un voyage ne peut pas être supprimée
            // (vérifié ici, sans dépendre des clés étrangères de la base)
            long nbVoyages = voyageDAO.lister().stream()
                    .filter(v -> v.getDestinations() != null
                            && v.getDestinations().stream().anyMatch(d -> d.getCode() == destination.getCode()))
                    .count();
            if (nbVoyages > 0) {
                return "Impossible de supprimer la destination " + destination.getNomVille()
                        + " : elle est utilisée par " + nbVoyages + " voyage(s).";
            }
            destinationDAO.supprimer(destination.getCode());
            return null; // Succès
        } catch (SQLIntegrityConstraintViolationException e) {
            // Règle métier : une destination utilisée par un voyage ne peut pas être supprimée
            return "Impossible de supprimer la destination " + destination.getNomVille()
                    + " : elle est utilisée par un ou plusieurs voyages.";
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getErrorCode() == 1451) {
                return "Impossible de supprimer la destination " + destination.getNomVille()
                        + " : elle est utilisée par un ou plusieurs voyages.";
            }
            return "Impossible de supprimer cette destination en base de données.";
        }
    }
}