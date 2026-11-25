package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import Modeles.Destination;
import util.ConnexionDB;

public class DestinationDAO {

    public int ajouter(Destination d) throws SQLException {
        String sql = "INSERT INTO Destination (nomville) VALUES (?)";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getNomVille());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    d.setCode(rs.getInt(1));
                    return d.getCode();
                }
            }
        }
        return -1;
    }

    public void modifier(Destination d) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE Destination SET nomville = ? WHERE code = ?")) {
            ps.setString(1, d.getNomVille());
            ps.setInt(2, d.getCode());
            ps.executeUpdate();
        }
    }

    public boolean existe(String nomVille) throws SQLException {
        return existe(nomVille, 0);
    }

    // Même contrôle en ignorant une destination (modification : on ne se compare pas à soi-même ; 0 = aucune)
    public boolean existe(String nomVille, int codeAIgnorer) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT 1 FROM Destination WHERE LOWER(TRIM(nomville)) = LOWER(?) AND code <> ?")) {
            ps.setString(1, nomVille.trim());
            ps.setInt(2, codeAIgnorer);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Échoue si la destination est utilisée par un voyage (clé étrangère)
    public void supprimer(int code) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Destination WHERE code = ?")) {
            ps.setInt(1, code);
            ps.executeUpdate();
        }
    }

    public List<Destination> lister() throws SQLException {
        List<Destination> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Destination ORDER BY nomville");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(new Destination(rs.getInt("code"), rs.getString("nomville")));
        }
        return liste;
    }
}