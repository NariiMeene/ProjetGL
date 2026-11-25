package DAO;

import java.sql.Connection;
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

    // Retourne le bus ou null s'il n'existe pas
    public Bus trouver(String matricule) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Bus WHERE matricule = ?")) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? creer(rs) : null;
            }
        }
    }

    public boolean existe(String matricule) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Bus WHERE matricule = ?")) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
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

    public List<Bus> lister() throws SQLException {
        List<Bus> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Bus ORDER BY matricule");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(creer(rs));
        }
        return liste;
    }

    private Bus creer(ResultSet rs) throws SQLException {
        return new Bus(rs.getString("matricule"), rs.getString("marque"),
                rs.getString("modele"), rs.getInt("nbplaces"), rs.getString("etat"));
    }
}