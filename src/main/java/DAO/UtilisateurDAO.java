package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import Modeles.Utilisateur;
import util.ConnexionDB;

public class UtilisateurDAO {

    // Authentifie un utilisateur et retourne l'objet complet (ou null si échec).
    // BINARY : le mot de passe est comparé en respectant majuscules/minuscules et accents
    // (la collation MySQL par défaut est insensible à la casse).
    public Utilisateur authentifier(String login, String motdepasse) throws SQLException {
        String sql = "SELECT * FROM Utilisateur WHERE login = ? AND BINARY motdepasse = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, motdepasse);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                        rs.getInt("id"),
                        rs.getString("login"),
                        rs.getString("motdepasse"),
                        rs.getString("role")
                    );
                }
                return null;
            }
        }
    }

    // Vrai si le login est déjà pris par un autre compte (idAIgnorer = 0 pour une création)
    public boolean existeLogin(String login, int idAIgnorer) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Utilisateur WHERE LOWER(login) = LOWER(?) AND id <> ?")) {
            ps.setString(1, login);
            ps.setInt(2, idAIgnorer);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int ajouter(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO Utilisateur (login, motdepasse, role) VALUES (?, ?, ?)";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotDePasse());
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
            ps.setString(2, u.getMotDePasse());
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

    // Liste des comptes
    public List<Utilisateur> lister() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Utilisateur ORDER BY login");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Utilisateur(
                    rs.getInt("id"),
                    rs.getString("login"),
                    rs.getString("motdepasse"),
                    rs.getString("role")
                ));
            }
        }
        return liste;
    }
}