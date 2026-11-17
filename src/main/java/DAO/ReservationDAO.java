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

public class ReservationDAO {

    /**
     * Ajoute une réservation si le voyage n'est pas complet et que le passager n'est pas déjà inscrit.
     */
    public void ajouter(Reservation r) throws SQLException {
        ajouter(r.getNumPassager(), r.getCodeVoyage());
    }

    public void ajouter(int numPassager, int codeVoyage) throws SQLException {
        String sqlCheck = "SELECT v.nbpersonneInscrite, b.nbplaces "
                        + "FROM Voyage v JOIN Bus b ON v.matricule = b.matricule "
                        + "WHERE v.codevoyage = ?";
        String sqlInsert = "INSERT INTO Effectuer (num, codevoyage) VALUES (?, ?)";
        String sqlUpdateVoyage = "UPDATE Voyage SET nbpersonneInscrite = nbpersonneInscrite + 1 WHERE codevoyage = ?";

        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            try {
                // 1. Vérifier la capacité du bus avant d'insérer
                try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                    psCheck.setInt(1, codeVoyage);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Voyage introuvable (code : " + codeVoyage + ").");
                        }
                        if (rs.getInt("nbpersonneInscrite") >= rs.getInt("nbplaces")) {
                            throw new SQLException("Ce voyage est complet, aucune place disponible.");
                        }
                    }
                }

                // 2. Insérer la réservation et incrémenter le compteur
                try (PreparedStatement ps1 = con.prepareStatement(sqlInsert);
                     PreparedStatement ps2 = con.prepareStatement(sqlUpdateVoyage)) {
                    ps1.setInt(1, numPassager);
                    ps1.setInt(2, codeVoyage);
                    ps1.executeUpdate();

                    ps2.setInt(1, codeVoyage);
                    ps2.executeUpdate();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Annule une réservation (supprime de Effectuer) et décrémente nbpersonneInscrite du voyage.
     */
    public void supprimer(Reservation r) throws SQLException {
        supprimer(r.getNumPassager(), r.getCodeVoyage());
    }

    public void supprimer(int numPassager, int codeVoyage) throws SQLException {
        String sqlDelete = "DELETE FROM Effectuer WHERE num = ? AND codevoyage = ?";
        String sqlUpdateVoyage = "UPDATE Voyage SET nbpersonneInscrite = nbpersonneInscrite - 1 WHERE codevoyage = ? AND nbpersonneInscrite > 0";

        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(sqlDelete);
                 PreparedStatement ps2 = con.prepareStatement(sqlUpdateVoyage)) {

                ps1.setInt(1, numPassager);
                ps1.setInt(2, codeVoyage);
                int lignesSupprimees = ps1.executeUpdate();

                if (lignesSupprimees > 0) {
                    ps2.setInt(1, codeVoyage);
                    ps2.executeUpdate();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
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
                   + "v.codevoyage, v.datedepart, v.duree, v.nbpersonneInscrite, v.heuredepart, v.prix, "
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
                   + "v.codevoyage, v.datedepart, v.duree, v.nbpersonneInscrite, v.heuredepart, v.prix, "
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
            rs.getDate("datedepart"),
            rs.getInt("duree"),
            rs.getInt("nbpersonneInscrite"),
            rs.getTime("heuredepart"),
            rs.getDouble("prix"),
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