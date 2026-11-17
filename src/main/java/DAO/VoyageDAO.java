package DAO;

import Modeles.Bus;
import Modeles.Destination;
import Modeles.Passager;
import Modeles.Voyage;
import util.ConnexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VoyageDAO {

    private static final String SELECT_VOYAGE =
        "SELECT v.codevoyage, v.datedepart, v.duree, v.nbpersonneInscrite, v.heuredepart, v.prix, v.matricule, "
        + "b.marque, b.modele, b.nbplaces, b.etat "
        + "FROM Voyage v JOIN Bus b ON v.matricule = b.matricule ";

    // Crée le voyage avec ses destinations (au moins une, règle 1..*)
    public int ajouter(Voyage v, List<Integer> codesDestinations) throws SQLException {
        if (codesDestinations == null || codesDestinations.isEmpty()) {
            throw new IllegalArgumentException("Un voyage doit avoir au moins une destination");
        }
        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            try {
                int code;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Voyage (datedepart, duree, nbpersonneInscrite, heuredepart, prix, matricule) VALUES (?, ?, 0, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDate(1, v.getDatedepart());
                    ps.setInt(2, v.getDuree());
                    ps.setTime(3, v.getHeuredepart());
                    ps.setDouble(4, v.getPrix());
                    ps.setString(5, v.getMatricule());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        code = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Constitue (codevoyage, code) VALUES (?, ?)")) {
                    for (int c : codesDestinations) {
                        ps.setInt(1, code);
                        ps.setInt(2, c);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
                v.setCodevoyage(code);
                v.setDestinations(listerDestinations(code));
                return code;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void modifier(Voyage v) throws SQLException {
        String sql = "UPDATE Voyage SET datedepart = ?, duree = ?, heuredepart = ?, prix = ?, matricule = ? WHERE codevoyage = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, v.getDatedepart());
            ps.setInt(2, v.getDuree());
            ps.setTime(3, v.getHeuredepart());
            ps.setDouble(4, v.getPrix());
            ps.setString(5, v.getMatricule());
            ps.setInt(6, v.getCodevoyage());
            ps.executeUpdate();
        }
    }

    public void affecterBus(int codevoyage, String matricule) throws SQLException {
        String sql = "UPDATE Voyage SET matricule = ? WHERE codevoyage = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, matricule);
            ps.setInt(2, codevoyage);
            ps.executeUpdate();
        }
    }

    // Les lignes de Effectuer et Constitue sont supprimées automatiquement (ON DELETE CASCADE)
    public void supprimer(int codevoyage) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Voyage WHERE codevoyage = ?")) {
            ps.setInt(1, codevoyage);
            ps.executeUpdate();
        }
    }

    public Voyage trouver(int codevoyage) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_VOYAGE + "WHERE v.codevoyage = ?")) {
            ps.setInt(1, codevoyage);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Voyage v = creer(rs);
                    v.setDestinations(listerDestinations(v.getCodevoyage()));
                    return v;
                }
            }
        }
        return null;
    }

    public List<Voyage> lister() throws SQLException {
        List<Voyage> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_VOYAGE + "ORDER BY v.datedepart, v.heuredepart");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Voyage v = creer(rs);
                v.setDestinations(listerDestinations(v.getCodevoyage()));
                liste.add(v);
            }
        }
        return liste;
    }

    // "consulter les voyages disponibles" : pas encore partis et pas complets
    public List<Voyage> listerDisponibles() throws SQLException {
        List<Voyage> liste = new ArrayList<>();
        String sql = SELECT_VOYAGE
                + "WHERE v.nbpersonneInscrite < b.nbplaces AND v.datedepart >= CURDATE() "
                + "ORDER BY v.datedepart, v.heuredepart";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Voyage v = creer(rs);
                v.setDestinations(listerDestinations(v.getCodevoyage()));
                liste.add(v);
            }
        }
        return liste;
    }

    // Les destinations d'un voyage (table Constitue)
    public List<Destination> listerDestinations(int codevoyage) throws SQLException {
        List<Destination> liste = new ArrayList<>();
        String sql = "SELECT d.code, d.nomville FROM Destination d "
                + "JOIN Constitue c ON d.code = c.code WHERE c.codevoyage = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codevoyage);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Destination(rs.getInt("code"), rs.getString("nomville")));
                }
            }
        }
        return liste;
    }


    private Voyage creer(ResultSet rs) throws SQLException {
        Bus b = new Bus(
                rs.getString("matricule"),
                rs.getString("marque"),
                rs.getString("modele"),
                rs.getInt("nbplaces"),
                rs.getString("etat")
        );
        return new Voyage(
                rs.getInt("codevoyage"),
                rs.getDate("datedepart"),
                rs.getInt("duree"),
                rs.getInt("nbpersonneInscrite"),
                rs.getTime("heuredepart"),
                rs.getDouble("prix"),
                b
        );
    }
}