package Logique;

import DAO.busDAO;
import Modeles.Bus;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BusLogique {

    private final busDAO busDAO = new busDAO();

    public List<Bus> getTousLesBus() {
        try {
            return busDAO.lister();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean ajouterBus(Bus nouveau) {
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

    public boolean basculerEtat(Bus bus) {
        if (bus == null) return false;
        String ancienEtat = bus.getEtat();
        bus.setEtat("En service".equals(ancienEtat) ? "Maintenance" : "En service");
        try {
            busDAO.modifier(bus);
            return true;
        } catch (SQLException e) {
            bus.setEtat(ancienEtat);
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerBus(Bus bus) {
        if (bus == null) return false;
        try {
            busDAO.supprimer(bus.getMatricule());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}