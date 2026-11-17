package Logique;

import DAO.PassagerDAO;
import Modeles.Passager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PassagerLogique {

    private final PassagerDAO passagerDAO = new PassagerDAO();

    public List<Passager> getTousLesPassagers() {
        try {
            return passagerDAO.lister();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean ajouterPassager(String nom, String prenom, String adresse, String telephone) {
        if (nom == null || nom.trim().isEmpty() || prenom == null || prenom.trim().isEmpty()) {
            return false;
        }
        try {
            Passager nouveau = new Passager(
                    0,
                    nom.trim(),
                    prenom.trim(),
                    adresse != null ? adresse.trim() : "",
                    telephone != null ? telephone.trim() : ""
            );
            return passagerDAO.ajouter(nouveau) != -1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerPassager(Passager passager) {
        if (passager == null) return false;
        try {
            passagerDAO.supprimer(passager.getNum());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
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