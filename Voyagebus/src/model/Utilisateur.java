package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.ConnexionDB;

public class Utilisateur {
    private int id;
    private String login;
    private String motdepasse;
    private String role;

    public Utilisateur() {}

    public Utilisateur(int id, String login, String motdepasse, String role) {
        this.id = id;
        this.login = login;
        this.motdepasse = motdepasse;
        this.role = role;
    }

    // Vérifie le login et le mot de passe dans la base
    public boolean authentifier(String login, String motdepasse) throws SQLException {
        String sql = "SELECT * FROM Utilisateur WHERE login = ? AND motdepasse = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, motdepasse);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this.id = rs.getInt("id");
                    this.login = rs.getString("login");
                    this.motdepasse = rs.getString("motdepasse");
                    this.role = rs.getString("role");
                    return true;
                }
                return false;
            }
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getMotdepasse() { return motdepasse; }
    public void setMotdepasse(String motdepasse) { this.motdepasse = motdepasse; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}