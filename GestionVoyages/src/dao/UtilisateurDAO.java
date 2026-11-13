package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Utilisateur;
import util.ConnexionDB;

public class UtilisateurDAO {

    public int ajouter(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO Utilisateur (login, motdepasse, role) VALUES (?, ?, ?)";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotdepasse());
            ps.setString(3, u.getRole());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getInt(1));
                    return u.getId();
                }
            }
        }
        return -1;
    }

    public void modifier(Utilisateur u) throws SQLException {
        String sql = "UPDATE Utilisateur SET login = ?, motdepasse = ?, role = ? WHERE id = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotdepasse());
            ps.setString(3, u.getRole());
            ps.setInt(4, u.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Utilisateur WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Liste des comptes (à filtrer sur role = "agent" dans l'interface si besoin)
    public List<Utilisateur> lister() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Utilisateur ORDER BY login");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Utilisateur(rs.getInt("id"), rs.getString("login"),
                        rs.getString("motdepasse"), rs.getString("role")));
            }
        }
        return liste;
    }
}