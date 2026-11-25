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
     * Exception métier : la réservation est refusée (voyage complet, conflit horaire, voyage introuvable...).
     * Ce n'est pas une erreur SQL ; son message peut être affiché tel quel à l'utilisateur.
     */
    public static class ReservationRefuseeException extends Exception {
        public ReservationRefuseeException(String message) {
            super(message);
        }
    }

    // Le nombre d'inscrits est toujours calculé (COUNT sur Effectuer), jamais stocké.
    private static final String SELECT_RESERVATION =
        "SELECT p.num, p.nom, p.prenom, p.adresse, p.telephone, "
      + "v.codevoyage, v.datedepart, v.duree, "
      + "(SELECT COUNT(*) FROM Effectuer ec WHERE ec.codevoyage = v.codevoyage) AS nbpersonneInscrite, "
      + "v.heuredepart, v.prix, b.matricule, b.marque, b.modele, b.nbplaces, b.etat "
      + "FROM Effectuer e "
      + "JOIN Passager p ON e.num = p.num "
      + "JOIN Voyage v ON e.codevoyage = v.codevoyage "
      + "JOIN Bus b ON v.matricule = b.matricule ";

    /**
     * Ajoute une réservation dans une seule transaction qui contrôle tout :
     * le passager et le voyage sont verrouillés (FOR UPDATE), donc deux agents qui réservent en même temps
     * sont traités l'un après l'autre. Sont vérifiés dans la transaction : conflit horaire du passager
     * et capacité du bus.
     */
    public void ajouter(int numPassager, int codeVoyage) throws SQLException, ReservationRefuseeException {
        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            try {
                // 1. Verrouiller le passager puis le voyage (toujours dans cet ordre : pas d'interblocage)
                try (PreparedStatement ps = con.prepareStatement("SELECT num FROM Passager WHERE num = ? FOR UPDATE")) {
                    ps.setInt(1, numPassager);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ReservationRefuseeException("Passager introuvable (n° : " + numPassager + ").");
                        }
                    }
                }

                Voyage nouveau;
                int capacite;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT v.datedepart, v.heuredepart, v.duree, b.nbplaces "
                      + "FROM Voyage v JOIN Bus b ON v.matricule = b.matricule "
                      + "WHERE v.codevoyage = ? FOR UPDATE")) {
                    ps.setInt(1, codeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ReservationRefuseeException(
                                    "Voyage introuvable ou sans bus valide (code : " + codeVoyage + ").");
                        }
                        nouveau = new Voyage(codeVoyage,
                                ConversionDates.versLocalDate(rs.getDate("datedepart")),
                                ConversionDates.versLocalTime(rs.getTime("heuredepart")),
                                rs.getInt("duree"), 0, 0, null);
                        capacite = rs.getInt("nbplaces");
                    }
                }

                // 2. Conflit horaire avec les autres voyages du passager
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT v.codevoyage, v.datedepart, v.heuredepart, v.duree "
                      + "FROM Effectuer e JOIN Voyage v ON e.codevoyage = v.codevoyage WHERE e.num = ?")) {
                    ps.setInt(1, numPassager);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Voyage existant = new Voyage(rs.getInt("codevoyage"),
                                    ConversionDates.versLocalDate(rs.getDate("datedepart")),
                                    ConversionDates.versLocalTime(rs.getTime("heuredepart")),
                                    rs.getInt("duree"), 0, 0, null);
                            if (nouveau.chevauche(existant)) {
                                throw new ReservationRefuseeException(
                                        "Conflit horaire : ce passager a déjà réservé le voyage #" + existant.getCodevoyage()
                                      + " le " + existant.getDateDepart() + " à " + existant.getDebut().toLocalTime()
                                      + " (durée " + existant.getDuree() + " jour(s)).");
                            }
                        }
                    }
                }

                // 3. Capacité du bus (nombre réel d'inscrits)
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Effectuer WHERE codevoyage = ?")) {
                    ps.setInt(1, codeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) >= capacite) {
                            throw new ReservationRefuseeException(
                                    "Ce voyage est complet (" + capacite + "/" + capacite + " places occupées).");
                        }
                    }
                }

                // 4. Insérer la réservation
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO Effectuer (num, codevoyage) VALUES (?, ?)")) {
                    ps.setInt(1, numPassager);
                    ps.setInt(2, codeVoyage);
                    ps.executeUpdate();
                }

                con.commit();
            } catch (SQLException | ReservationRefuseeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Déplace la réservation d'un passager vers un autre voyage, dans une seule transaction qui refait les mêmes
     * contrôles qu'à l'ajout : le passager et le nouveau voyage sont verrouillés (FOR UPDATE), puis sont vérifiés
     * la réservation d'origine, l'absence de doublon, le conflit horaire du passager (sans compter le voyage qu'il
     * quitte) et la capacité du bus du nouveau voyage.
     */
    public void modifier(int numPassager, int ancienCodeVoyage, int nouveauCodeVoyage)
            throws SQLException, ReservationRefuseeException {
        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            try {
                // 1. Verrouiller le passager puis le nouveau voyage (même ordre que l'ajout : pas d'interblocage)
                try (PreparedStatement ps = con.prepareStatement("SELECT num FROM Passager WHERE num = ? FOR UPDATE")) {
                    ps.setInt(1, numPassager);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ReservationRefuseeException("Passager introuvable (n° : " + numPassager + ").");
                        }
                    }
                }

                Voyage nouveau;
                int capacite;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT v.datedepart, v.heuredepart, v.duree, b.nbplaces "
                      + "FROM Voyage v JOIN Bus b ON v.matricule = b.matricule "
                      + "WHERE v.codevoyage = ? FOR UPDATE")) {
                    ps.setInt(1, nouveauCodeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ReservationRefuseeException(
                                    "Voyage introuvable ou sans bus valide (code : " + nouveauCodeVoyage + ").");
                        }
                        nouveau = new Voyage(nouveauCodeVoyage,
                                ConversionDates.versLocalDate(rs.getDate("datedepart")),
                                ConversionDates.versLocalTime(rs.getTime("heuredepart")),
                                rs.getInt("duree"), 0, 0, null);
                        capacite = rs.getInt("nbplaces");
                    }
                }

                // 2. La réservation d'origine doit encore exister
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT 1 FROM Effectuer WHERE num = ? AND codevoyage = ?")) {
                    ps.setInt(1, numPassager);
                    ps.setInt(2, ancienCodeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ReservationRefuseeException("Cette réservation n'existe plus.");
                        }
                    }
                }

                // 3. Le passager ne doit pas être déjà inscrit sur le nouveau voyage
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT 1 FROM Effectuer WHERE num = ? AND codevoyage = ?")) {
                    ps.setInt(1, numPassager);
                    ps.setInt(2, nouveauCodeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new ReservationRefuseeException(
                                    "Ce passager est déjà inscrit sur le voyage #" + nouveauCodeVoyage + ".");
                        }
                    }
                }

                // 4. Conflit horaire avec les AUTRES voyages du passager (celui qu'il quitte ne compte pas)
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT v.codevoyage, v.datedepart, v.heuredepart, v.duree "
                      + "FROM Effectuer e JOIN Voyage v ON e.codevoyage = v.codevoyage "
                      + "WHERE e.num = ? AND e.codevoyage <> ?")) {
                    ps.setInt(1, numPassager);
                    ps.setInt(2, ancienCodeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Voyage existant = new Voyage(rs.getInt("codevoyage"),
                                    ConversionDates.versLocalDate(rs.getDate("datedepart")),
                                    ConversionDates.versLocalTime(rs.getTime("heuredepart")),
                                    rs.getInt("duree"), 0, 0, null);
                            if (nouveau.chevauche(existant)) {
                                throw new ReservationRefuseeException(
                                        "Conflit horaire : ce passager a déjà réservé le voyage #" + existant.getCodevoyage()
                                      + " le " + existant.getDateDepart() + " à " + existant.getDebut().toLocalTime()
                                      + " (durée " + existant.getDuree() + " jour(s)).");
                            }
                        }
                    }
                }

                // 5. Capacité du bus du nouveau voyage (nombre réel d'inscrits)
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Effectuer WHERE codevoyage = ?")) {
                    ps.setInt(1, nouveauCodeVoyage);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) >= capacite) {
                            throw new ReservationRefuseeException(
                                    "Ce voyage est complet (" + capacite + "/" + capacite + " places occupées).");
                        }
                    }
                }

                // 6. Déplacer la réservation
                int lignes;
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE Effectuer SET codevoyage = ? WHERE num = ? AND codevoyage = ?")) {
                    ps.setInt(1, nouveauCodeVoyage);
                    ps.setInt(2, numPassager);
                    ps.setInt(3, ancienCodeVoyage);
                    lignes = ps.executeUpdate();
                }
                if (lignes == 0) {
                    throw new ReservationRefuseeException("Cette réservation n'existe plus.");
                }

                con.commit();
            } catch (SQLException | ReservationRefuseeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Annule une réservation (supprime la ligne de Effectuer)
    public void supprimer(int numPassager, int codeVoyage) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Effectuer WHERE num = ? AND codevoyage = ?")) {
            ps.setInt(1, numPassager);
            ps.setInt(2, codeVoyage);
            ps.executeUpdate();
        }
    }

    // Vérifie si un passager a déjà réservé ce voyage
    public boolean existe(int numPassager, int codeVoyage) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Effectuer WHERE num = ? AND codevoyage = ?")) {
            ps.setInt(1, numPassager);
            ps.setInt(2, codeVoyage);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Nombre de passagers inscrits sur un voyage
    public int compterParVoyage(int codeVoyage) throws SQLException {
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Effectuer WHERE codevoyage = ?")) {
            ps.setInt(1, codeVoyage);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Toutes les réservations (jointure Passager + Voyage + Bus)
    public List<Reservation> lister() throws SQLException {
        return executer(SELECT_RESERVATION + "ORDER BY v.datedepart DESC, v.heuredepart, p.nom", null);
    }

    public List<Reservation> listerParVoyage(int codeVoyage) throws SQLException {
        return executer(SELECT_RESERVATION + "WHERE v.codevoyage = ? ORDER BY p.nom, p.prenom", codeVoyage);
    }

    public List<Reservation> listerParPassager(int numPassager) throws SQLException {
        return executer(SELECT_RESERVATION + "WHERE p.num = ? ORDER BY v.datedepart DESC, v.heuredepart", numPassager);
    }

    private List<Reservation> executer(String sql, Integer parametre) throws SQLException {
        List<Reservation> liste = new ArrayList<>();
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametre != null) {
                ps.setInt(1, parametre);
            }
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