package DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Modeles.Bus;
import util.ConnexionDB;

public class busDAO {

    public void ajouter(Bus b) throws SQLException {
        String sql = "INSERT INTO Bus (matricule, marque, modele, nbplaces, etat) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getMatricule());
            ps.setString(2, b.getMarque());
            ps.setString(3, b.getModele());
            ps.setInt(4, b.getNbplaces());
            ps.setString(5, b.getEtat());
            ps.executeUpdate();
        }
    }

    public void modifier(Bus b) throws SQLException {
        String sql = "UPDATE Bus SET marque = ?, modele = ?, nbplaces = ?, etat = ? WHERE matricule = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getMarque());
            ps.setString(2, b.getModele());
            ps.setInt(3, b.getNbplaces());
            ps.setString(4, b.getEtat());
            ps.setString(5, b.getMatricule());
            ps.executeUpdate();
        }
    }

    // Échoue si le bus est utilisé par un voyage (clé étrangère)
    public void supprimer(String matricule) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Bus WHERE matricule = ?")) {
            ps.setString(1, matricule);
            ps.executeUpdate();
        }
    }

    public Bus trouver(String matricule) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Bus WHERE matricule = ?")) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return creer(rs);
            }
        }
        return null;
    }

    public List<Bus> lister() throws SQLException {
        List<Bus> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Bus ORDER BY matricule");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(creer(rs));
        }
        return liste;
    }

    // "consulter bus dispo" : bus libres pendant la période [dateDepart, dateDepart + duree jours]
    public List<Bus> listerDisponibles(Date dateDepart, int duree) throws SQLException {
        String sql = "SELECT * FROM Bus b WHERE NOT EXISTS ("
                + "SELECT 1 FROM Voyage v WHERE v.matricule = b.matricule "
                + "AND v.datedepart < DATE_ADD(?, INTERVAL ? DAY) "
                + "AND DATE_ADD(v.datedepart, INTERVAL v.duree DAY) > ?)";
        List<Bus> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, dateDepart);
            ps.setInt(2, duree);
            ps.setDate(3, dateDepart);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(creer(rs));
            }
        }
        return liste;
    }

    private Bus creer(ResultSet rs) throws SQLException {
        return new Bus(rs.getString("matricule"), rs.getString("marque"),
                rs.getString("modele"), rs.getInt("nbplaces"), rs.getString("etat"));
    }
}
