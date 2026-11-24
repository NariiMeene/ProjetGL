package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Modeles.Bus;
import Modeles.Destination;
import Modeles.Passager;
import Modeles.Reservation;
import Modeles.Voyage;
import util.ConnexionDB;
import util.ConversionDates;

public class ReservationDAO {

    /**
     * Exception levée quand la réservation est refusée pour une raison métier
     * (voyage complet, voyage introuvable...). Son message peut être affiché tel quel à l'utilisateur.
     */
    public static class ReservationRefuseeException extends SQLException {
        public ReservationRefuseeException(String message) {
            super(message);
        }
    }

    /**
     * Ajoute une réservation si le voyage n'est pas complet.
     * La ligne du voyage est verrouillée (FOR UPDATE) pendant la transaction : deux agents qui réservent
     * en même temps sont traités l'un après l'autre, donc la capacité du bus ne peut pas être dépassée.
     * Le nombre d'inscrits est calculé avec COUNT(*) sur Effectuer (plus de compteur à maintenir).
     */
    public void ajouter(int numPassager, int codeVoyage) throws SQLException {
        String sqlVerrou = "SELECT matricule FROM Voyage WHERE codevoyage = ? FOR UPDATE";
        String sqlCapacite = "SELECT nbplaces FROM Bus WHERE matricule = ?";
        String sqlNbInscrits = "SELECT COUNT(*) FROM Effectuer WHERE codevoyage = ?";
        String sqlInsert = "INSERT INTO Effectuer (num, codevoyage) VALUES (?, ?)";

        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            try {
                // 1. Verrouiller le voyage (et récupérer son bus)
                String matricule;
                try (PreparedStatement ps = con.prepareStatement(sqlVerrou)) {
                    ps.setInt(1, codeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ReservationRefuseeException("Voyage introuvable (code : " + codeVoyage + ").");
                        }
                        matricule = rs.getString(1);
                    }
                }

                // 2. Capacité du bus
                int capacite;
                try (PreparedStatement ps = con.prepareStatement(sqlCapacite)) {
                    ps.setString(1, matricule);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ReservationRefuseeException("Bus du voyage introuvable (matricule : " + matricule + ").");
                        }
                        capacite = rs.getInt(1);
                    }
                }

                // 3. Nombre réel d'inscrits (calculé, jamais stocké)
                int inscrits;
                try (PreparedStatement ps = con.prepareStatement(sqlNbInscrits)) {
                    ps.setInt(1, codeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        inscrits = rs.getInt(1);
                    }
                }
                if (inscrits >= capacite) {
                    throw new ReservationRefuseeException("Ce voyage est complet, aucune place disponible.");
                }

                // 4. Insérer la réservation
                try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                    ps.setInt(1, numPassager);
                    ps.setInt(2, codeVoyage);
                    ps.executeUpdate();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Annule une réservation (supprime la ligne de Effectuer).
     * Le nombre d'inscrits étant calculé, il n'y a rien d'autre à mettre à jour.
     */
    public void supprimer(int numPassager, int codeVoyage) throws SQLException {
        String sqlDelete = "DELETE FROM Effectuer WHERE num = ? AND codevoyage = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlDelete)) {
            ps.setInt(1, numPassager);
            ps.setInt(2, codeVoyage);
            ps.executeUpdate();
        }
    }

    /**
     * Vérifie si un passager a déjà réservé ce voyage.
     */
    public boolean existe(int numPassager, int codeVoyage) throws SQLException {
        String sql = "SELECT 1 FROM Effectuer WHERE num = ? AND codevoyage = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numPassager);
            ps.setInt(2, codeVoyage);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Liste toutes les réservations avec jointure complète Passager + Voyage + Bus.
     */
    public List<Reservation> lister() throws SQLException {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT p.num, p.nom, p.prenom, p.adresse, p.telephone, "
                   + "v.codevoyage, v.datedepart, v.duree, (SELECT COUNT(*) FROM Effectuer ec WHERE ec.codevoyage = v.codevoyage) AS nbpersonneInscrite, v.heuredepart, v.prix, "
                   + "b.matricule, b.marque, b.modele, b.nbplaces, b.etat "
                   + "FROM Effectuer e "
                   + "JOIN Passager p ON e.num = p.num "
                   + "JOIN Voyage v ON e.codevoyage = v.codevoyage "
                   + "JOIN Bus b ON v.matricule = b.matricule "
                   + "ORDER BY v.datedepart DESC, v.heuredepart, p.nom";

        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(creer(con, rs));
            }
        }
        return liste;
    }

    /**
     * Liste les réservations d'un voyage spécifique.
     */
    public List<Reservation> listerParVoyage(int codeVoyage) throws SQLException {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT p.num, p.nom, p.prenom, p.adresse, p.telephone, "
                   + "v.codevoyage, v.datedepart, v.duree, (SELECT COUNT(*) FROM Effectuer ec WHERE ec.codevoyage = v.codevoyage) AS nbpersonneInscrite, v.heuredepart, v.prix, "
                   + "b.matricule, b.marque, b.modele, b.nbplaces, b.etat "
                   + "FROM Effectuer e "
                   + "JOIN Passager p ON e.num = p.num "
                   + "JOIN Voyage v ON e.codevoyage = v.codevoyage "
                   + "JOIN Bus b ON v.matricule = b.matricule "
                   + "WHERE v.codevoyage = ? "
                   + "ORDER BY p.nom, p.prenom";

        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codeVoyage);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(creer(con, rs));
                }
            }
        }
        return liste;
    }

    private Reservation creer(Connection con, ResultSet rs) throws SQLException {
        Passager p = new Passager(
            rs.getInt("num"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("adresse"),
            rs.getString("telephone")
        );

        Bus b = new Bus(
            rs.getString("matricule"),
            rs.getString("marque"),
            rs.getString("modele"),
            rs.getInt("nbplaces"),
            rs.getString("etat")
        );

        int codeVoyage = rs.getInt("codevoyage");
        Voyage v = new Voyage(
            codeVoyage,
            ConversionDates.versLocalDate(rs.getDate("datedepart")),
            ConversionDates.versLocalTime(rs.getTime("heuredepart")),
            rs.getInt("duree"),
            rs.getDouble("prix"),
            rs.getInt("nbpersonneInscrite"),
            b
        );
        v.setDestinations(chargerDestinations(con, codeVoyage));

        return new Reservation(p, v);
    }

    private List<Destination> chargerDestinations(Connection con, int codeVoyage) throws SQLException {
        List<Destination> liste = new ArrayList<>();
        String sql = "SELECT d.code, d.nomville FROM Destination d "
                   + "JOIN Constitue c ON d.code = c.code WHERE c.codevoyage = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codeVoyage);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Destination(rs.getInt("code"), rs.getString("nomville")));
                }
            }
        }
        return liste;
    }
}