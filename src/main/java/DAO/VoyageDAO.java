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

    /**
     * Exception métier : la modification du voyage est refusée (voyage ou bus introuvable, créneau du bus pris,
     * capacité insuffisante, conflit horaire d'un passager inscrit).
     * Ce n'est pas une erreur SQL ; son message peut être affiché tel quel à l'utilisateur.
     */
    public static class ModificationRefuseeException extends Exception {
        public ModificationRefuseeException(String message) {
            super(message);
        }
    }

    /**
     * Modifie le voyage et ses destinations dans une seule transaction. Le voyage et le bus sont verrouillés
     * (FOR UPDATE) puis sont revérifiés : disponibilité du bus sur le nouveau créneau, capacité du bus par rapport
     * aux passagers déjà inscrits, et conflit horaire de ces passagers avec leurs autres voyages.
     */
    public void modifier(Voyage v, List<Integer> codesDestinations) throws SQLException, ModificationRefuseeException {
        if (codesDestinations == null || codesDestinations.isEmpty()) {
            throw new IllegalArgumentException("Un voyage doit avoir au moins une destination");
        }
        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            try {
                // 1. Verrouiller le voyage
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT codevoyage FROM Voyage WHERE codevoyage = ? FOR UPDATE")) {
                    ps.setInt(1, v.getCodevoyage());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ModificationRefuseeException("Voyage introuvable (code : " + v.getCodevoyage() + ").");
                        }
                    }
                }

                // 2. Verrouiller le bus et lire sa capacité
                int capacite;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT nbplaces FROM Bus WHERE matricule = ? FOR UPDATE")) {
                    ps.setString(1, v.getMatricule());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ModificationRefuseeException("Le bus " + v.getMatricule() + " est introuvable.");
                        }
                        capacite = rs.getInt(1);
                    }
                }

                // 3. Le bus ne doit pas être pris par un AUTRE voyage sur le nouveau créneau
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT datedepart, heuredepart, duree FROM Voyage WHERE matricule = ? AND codevoyage <> ?")) {
                    ps.setString(1, v.getMatricule());
                    ps.setInt(2, v.getCodevoyage());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Voyage autre = new Voyage(0,
                                    ConversionDates.versLocalDate(rs.getDate("datedepart")),
                                    ConversionDates.versLocalTime(rs.getTime("heuredepart")),
                                    rs.getInt("duree"), 0, 0, null);
                            if (v.chevauche(autre)) {
                                throw new ModificationRefuseeException("Le bus " + v.getMatricule()
                                        + " est déjà affecté à un autre voyage sur ce créneau horaire.");
                            }
                        }
                    }
                }

                // 4. La capacité du bus doit couvrir les passagers déjà inscrits
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Effectuer WHERE codevoyage = ?")) {
                    ps.setInt(1, v.getCodevoyage());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        int inscrits = rs.getInt(1);
                        if (inscrits > capacite) {
                            throw new ModificationRefuseeException("Capacité insuffisante : le bus " + v.getMatricule()
                                    + " a " + capacite + " place(s) pour " + inscrits + " passager(s) inscrit(s).");
                        }
                    }
                }

                // 5. Aucun passager inscrit ne doit se retrouver en conflit avec un autre de ses voyages
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT e.num, w.codevoyage, w.datedepart, w.heuredepart, w.duree "
                      + "FROM Effectuer e JOIN Voyage w ON e.codevoyage = w.codevoyage "
                      + "WHERE e.codevoyage <> ? AND e.num IN (SELECT num FROM Effectuer WHERE codevoyage = ?)")) {
                    ps.setInt(1, v.getCodevoyage());
                    ps.setInt(2, v.getCodevoyage());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Voyage autre = new Voyage(rs.getInt("codevoyage"),
                                    ConversionDates.versLocalDate(rs.getDate("datedepart")),
                                    ConversionDates.versLocalTime(rs.getTime("heuredepart")),
                                    rs.getInt("duree"), 0, 0, null);
                            if (v.chevauche(autre)) {
                                throw new ModificationRefuseeException("Conflit horaire : le passager n° " + rs.getInt("num")
                                        + " est déjà inscrit sur le voyage #" + autre.getCodevoyage()
                                        + " à cette période.");
                            }
                        }
                    }
                }

                // 6. Mettre à jour le voyage
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE Voyage SET datedepart = ?, duree = ?, heuredepart = ?, prix = ?, matricule = ? WHERE codevoyage = ?")) {
                    ps.setDate(1, ConversionDates.versSql(v.getDateDepart()));
                    ps.setInt(2, v.getDuree());
                    ps.setTime(3, ConversionDates.versSql(v.getHeureDepart()));
                    ps.setDouble(4, v.getPrix());
                    ps.setString(5, v.getMatricule());
                    ps.setInt(6, v.getCodevoyage());
                    ps.executeUpdate();
                }

                // 7. Remplacer les destinations
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM Constitue WHERE codevoyage = ?")) {
                    ps.setInt(1, v.getCodevoyage());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Constitue (codevoyage, code) VALUES (?, ?)")) {
                    for (int c : codesDestinations) {
                        ps.setInt(1, v.getCodevoyage());
                        ps.setInt(2, c);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                con.commit();
            } catch (SQLException | ModificationRefuseeException e) {
                con.rollback();
                throw e;
            }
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