package DAO;

import Modeles.Bus;
import Modeles.Destination;
import Modeles.Voyage;
import util.ConnexionDB;
import util.ConversionDates;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VoyageDAO {

    private static final String SELECT_VOYAGE =
        "SELECT v.codevoyage, v.datedepart, v.duree, (SELECT COUNT(*) FROM Effectuer ec WHERE ec.codevoyage = v.codevoyage) AS nbpersonneInscrite, v.heuredepart, v.prix, v.matricule, "
        + "b.marque, b.modele, b.nbplaces, b.etat "
        + "FROM Voyage v JOIN Bus b ON v.matricule = b.matricule ";

    /**
     * Exception métier : le bus ne peut pas recevoir le voyage (introuvable ou créneau déjà occupé).
     * Ce n'est pas une erreur SQL ; son message peut être affiché tel quel à l'utilisateur.
     */
    public static class BusIndisponibleException extends Exception {
        public BusIndisponibleException(String message) {
            super(message);
        }
    }

    // Crée le voyage avec ses destinations (au moins une, règle 1..*).
    // Le bus est verrouillé (FOR UPDATE) et son créneau revérifié dans la même transaction que l'insertion :
    // deux ajouts simultanés sur le même bus sont traités l'un après l'autre.
    public int ajouter(Voyage v, List<Integer> codesDestinations) throws SQLException, BusIndisponibleException {
        if (codesDestinations == null || codesDestinations.isEmpty()) {
            throw new IllegalArgumentException("Un voyage doit avoir au moins une destination");
        }
        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            try {
                // 1. Verrouiller le bus
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT matricule FROM Bus WHERE matricule = ? FOR UPDATE")) {
                    ps.setString(1, v.getMatricule());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new BusIndisponibleException("Le bus " + v.getMatricule() + " est introuvable.");
                        }
                    }
                }

                // 2. Revérifier le chevauchement avec les voyages existants du bus
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT datedepart, heuredepart, duree FROM Voyage WHERE matricule = ?")) {
                    ps.setString(1, v.getMatricule());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Voyage existant = new Voyage(0,
                                    ConversionDates.versLocalDate(rs.getDate("datedepart")),
                                    ConversionDates.versLocalTime(rs.getTime("heuredepart")),
                                    rs.getInt("duree"), 0, 0, null);
                            if (v.chevauche(existant)) {
                                throw new BusIndisponibleException("Le bus " + v.getMatricule()
                                        + " est déjà affecté à un autre voyage sur ce créneau horaire.");
                            }
                        }
                    }
                }

                // 3. Insérer le voyage puis ses destinations
                int code;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Voyage (datedepart, duree, heuredepart, prix, matricule) VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDate(1, ConversionDates.versSql(v.getDateDepart()));
                    ps.setInt(2, v.getDuree());
                    ps.setTime(3, ConversionDates.versSql(v.getHeureDepart()));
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
            } catch (SQLException | BusIndisponibleException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void modifier(Voyage v) throws SQLException {
        String sql = "UPDATE Voyage SET datedepart = ?, duree = ?, heuredepart = ?, prix = ?, matricule = ? WHERE codevoyage = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, ConversionDates.versSql(v.getDateDepart()));
            ps.setInt(2, v.getDuree());
            ps.setTime(3, ConversionDates.versSql(v.getHeureDepart()));
            ps.setDouble(4, v.getPrix());
            ps.setString(5, v.getMatricule());
            ps.setInt(6, v.getCodevoyage());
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

    // Les voyages d'un bus (requête ciblée au lieu de tout charger)
    public List<Voyage> listerParBus(String matricule) throws SQLException {
        List<Voyage> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_VOYAGE + "WHERE v.matricule = ? ORDER BY v.datedepart, v.heuredepart")) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(creer(rs));
                }
            }
        }
        return liste;
    }

    // Nombre de voyages qui utilisent une destination
    public int compterParDestination(int codeDestination) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Constitue WHERE code = ?")) {
            ps.setInt(1, codeDestination);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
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
                ConversionDates.versLocalDate(rs.getDate("datedepart")),
                ConversionDates.versLocalTime(rs.getTime("heuredepart")),
                rs.getInt("duree"),
                rs.getDouble("prix"),
                rs.getInt("nbpersonneInscrite"),
                b
        );
    }
}