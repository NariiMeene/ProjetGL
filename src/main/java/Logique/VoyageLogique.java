package Logique;

import DAO.ReservationDAO;
import DAO.VoyageDAO;
import Modeles.Destination;
import Modeles.Voyage;
import util.ConnexionDB;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VoyageLogique {

    private final VoyageDAO voyageDAO = new VoyageDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final BusLogique busLogique = new BusLogique();

    public List<Voyage> getTousLesVoyages() {
        try {
            return voyageDAO.lister();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Voyage> getVoyagesDisponibles() {
        try {
            return voyageDAO.listerDisponibles();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Voyage rechercherParCode(int codeVoyage) {
        try {
            return voyageDAO.trouver(codeVoyage);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Vérifie si le bus est disponible sur le créneau [dateDepart + heureDepart, + duree]
    public boolean estBusDisponible(String matricule, LocalDate dateDepart, LocalTime heureDepart, int duree) {
        if (matricule == null || dateDepart == null || heureDepart == null || duree <= 0) {
            return false;
        }
        LocalDateTime debutNouv = LocalDateTime.of(dateDepart, heureDepart);
        LocalDateTime finNouv = debutNouv.plusDays(duree);

        for (Voyage v : getTousLesVoyages()) {
            if (v.getMatricule() != null && v.getMatricule().equalsIgnoreCase(matricule.trim()) && v.getDatedepart() != null) {
                LocalDate dateEx = v.getDatedepart().toLocalDate();
                LocalTime heureEx = v.getHeuredepart() != null ? v.getHeuredepart().toLocalTime() : LocalTime.of(8, 0);
                LocalDateTime debutEx = LocalDateTime.of(dateEx, heureEx);
                LocalDateTime finEx = debutEx.plusDays(v.getDuree());

                boolean chevauchement = debutNouv.isBefore(finEx) && finNouv.isAfter(debutEx);
                if (debutNouv.equals(debutEx) || chevauchement) {
                    return false; // Le bus est déjà en voyage sur ce créneau
                }
            }
        }
        return true;
    }

    public List<Voyage> rechercherVoyages(String requete) {
        List<Voyage> tous = getTousLesVoyages();
        if (requete == null || requete.trim().isEmpty()) {
            return tous;
        }
        String r = requete.trim().toLowerCase();

        return tous.stream()
                .filter(v -> String.valueOf(v.getCodevoyage()).contains(r)
                        || (v.getCodeDest() != null && v.getCodeDest().toLowerCase().contains(r))
                        || (v.getDatedepart() != null && v.getDatedepart().toString().contains(r))
                        || (v.getHeuredepart() != null && v.getHeuredepart().toString().contains(r))
                        || (v.getMatricule() != null && v.getMatricule().toLowerCase().contains(r)))
                .collect(Collectors.toList());
    }

    public boolean ajouterVoyage(LocalDate dateDepart, LocalTime heureDepart, int duree, double prix, String matricule, List<Destination> destinations) {
        if (!estGerant() || dateDepart == null || heureDepart == null || duree <= 0 || prix < 0
                || matricule == null || matricule.trim().isEmpty()
                || destinations == null || destinations.isEmpty()) {
            return false;
        }
        // Règle métier : un bus en maintenance ne peut pas recevoir un nouveau voyage
        boolean busEnService = busLogique.getTousLesBus().stream()
                .anyMatch(b -> b.getMatricule() != null
                        && b.getMatricule().equalsIgnoreCase(matricule.trim())
                        && "En service".equalsIgnoreCase(b.getEtat()));
        if (!busEnService) {
            return false;
        }
        // Règle métier : pas de voyage dans le passé
        if (LocalDateTime.of(dateDepart, heureDepart).isBefore(LocalDateTime.now())) {
            return false;
        }
        if (!estBusDisponible(matricule, dateDepart, heureDepart, duree)) {
            return false;
        }

        try {
            Voyage nouveauVoyage = new Voyage(
                    0,
                    Date.valueOf(dateDepart),
                    duree,
                    0,
                    Time.valueOf(heureDepart),
                    prix,
                    null
            );
            nouveauVoyage.setMatricule(matricule.trim());

            List<Integer> codesDestinations = destinations.stream()
                    .map(Destination::getCode)
                    .collect(Collectors.toList());

            return voyageDAO.ajouter(nouveauVoyage, codesDestinations) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean ajouterVoyage(LocalDate dateDepart, int duree, double prix, String matricule, List<Destination> destinations) {
        return ajouterVoyage(dateDepart, LocalTime.of(8, 0), duree, prix, matricule, destinations);
    }

    public boolean affecterDestination(int codeVoyage, Destination destination) {
        if (!estGerant() || destination == null) return false;
        String sql = "INSERT INTO Constitue (codevoyage, code) VALUES (?, ?)";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codeVoyage);
            ps.setInt(2, destination.getCode());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean retirerDestination(int codeVoyage, int codeDestination) {
        if (!estGerant()) return false;
        String sql = "DELETE FROM Constitue WHERE codevoyage = ? AND code = ?";
        try (Connection con = ConnexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codeVoyage);
            ps.setInt(2, codeDestination);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Nombre de réservations d'un voyage
    public int compterReservations(int codeVoyage) {
        try {
            return reservationDAO.listerParVoyage(codeVoyage).size();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Vrai si la date + heure de départ du voyage sont déjà passées
    public boolean voyageEstParti(Voyage v) {
        if (v == null || v.getDatedepart() == null) return false;
        LocalTime heure = v.getHeuredepart() != null
                ? v.getHeuredepart().toLocalTime()
                : LocalTime.of(8, 0);
        return LocalDateTime.of(v.getDatedepart().toLocalDate(), heure).isBefore(LocalDateTime.now());
    }

    // Supprime un voyage (retourne null si succès, sinon le message d'erreur).
    // Voyage à venir avec réservations : justification obligatoire.
    // Voyage déjà parti : pas de justification (l'avertissement est fait par l'écran).
    // Dans tous les cas, les réservations du voyage sont supprimées avec lui.
    public String supprimerVoyage(Voyage voyage, String justification) {
        if (!estGerant()) {
            return "Seul l'administrateur peut supprimer un voyage.";
        }
        if (voyage == null) {
            return "Aucun voyage sélectionné.";
        }
        try {
            int nbReservations = reservationDAO.listerParVoyage(voyage.getCodevoyage()).size();
            if (nbReservations > 0 && !voyageEstParti(voyage)
                    && (justification == null || justification.trim().length() < 5)) {
                return "Ce voyage a " + nbReservations + " réservation(s) : une justification "
                        + "(5 caractères minimum) est obligatoire pour le supprimer.";
            }
            voyageDAO.supprimer(voyage.getCodevoyage());
            return null; // Succès
        } catch (SQLException e) {
            e.printStackTrace();
            return "Impossible de supprimer ce voyage en base de données.";
        }
    }

    private boolean estGerant() {
        if (AuthentificationLogique.utilisateurConnecte == null) {
            return false;
        }
        String role = AuthentificationLogique.utilisateurConnecte.getRole();
        return "ADMIN".equalsIgnoreCase(role) || "gerant".equalsIgnoreCase(role);
    }
}