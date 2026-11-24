package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import Modeles.Passager;
import util.ConnexionDB;

public class PassagerDAO {

    public int ajouter(Passager p) throws SQLException {
        String sql = "INSERT INTO Passager (nom, prenom, adresse, telephone) VALUES (?, ?, ?, ?)";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getAdresse());
            ps.setString(4, p.getTelephone());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setNum(rs.getInt(1));
                    return p.getNum();
                }
            }
        }
        return -1;
    }

    public void modifier(Passager p) throws SQLException {
        String sql = "UPDATE Passager SET nom = ?, prenom = ?, adresse = ?, telephone = ? WHERE num = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getAdresse());
            ps.setString(4, p.getTelephone());
            ps.setInt(5, p.getNum());
            ps.executeUpdate();
        }
    }

    // Supprime le passager. Le nombre d'inscrits des voyages est calculé (COUNT sur Effectuer),
    // il n'y a donc plus de compteur à décrémenter. La couche logique refuse la suppression
    // d'un passager qui a des réservations (pour conserver l'historique).
    public void supprimer(int num) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Passager WHERE num = ?")) {
            ps.setInt(1, num);
            ps.executeUpdate();
        }
    }

    public List<Passager> lister() throws SQLException {
        List<Passager> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Passager ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(creer(rs));
        }
        return liste;
    }

    private Passager creer(ResultSet rs) throws SQLException {
        return new Passager(rs.getInt("num"), rs.getString("nom"), rs.getString("prenom"),
                rs.getString("adresse"), rs.getString("telephone"));
    }
}