package Logique;

import DAO.DestinationDAO;
import Modeles.Destination;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DestinationLogique {

    private final DestinationDAO destinationDAO = new DestinationDAO();

    public List<Destination> getToutesLesDestinations() {
        try {
            return destinationDAO.lister();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean ajouterDestination(String nomVille) {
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
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerDestination(Destination destination) {
        if (destination == null) return false;
        try {
            destinationDAO.supprimer(destination.getCode());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}