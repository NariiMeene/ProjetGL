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

    // Le nombre d'inscrits d'un voyage est calculé (COUNT sur Effectuer) : il n'y a aucun compteur à mettre à jour.
    public void supprimer(int num) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Passager WHERE num = ?")) {
            ps.setInt(1, num);
            ps.executeUpdate();
        }
    }

    // Vrai si un passager avec le même nom, prénom et téléphone existe déjà (insensible à la casse)
    public Passager trouverDoublon(String nom, String prenom, String telephone) throws SQLException {
        return trouverDoublon(nom, prenom, telephone, 0);
    }

    // Même contrôle en ignorant un passager (modification : on ne se compare pas à soi-même ; 0 = aucun)
    public Passager trouverDoublon(String nom, String prenom, String telephone, int numAIgnorer) throws SQLException {
        String sql = "SELECT * FROM Passager WHERE LOWER(TRIM(nom)) = LOWER(?) AND LOWER(TRIM(prenom)) = LOWER(?) "
                   + "AND TRIM(COALESCE(telephone, '')) = ? AND num <> ? LIMIT 1";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nom.trim());
            ps.setString(2, prenom.trim());
            ps.setString(3, telephone == null ? "" : telephone.trim());
            ps.setInt(4, numAIgnorer);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? creer(rs) : null;
            }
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