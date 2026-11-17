package Logique;

import DAO.ReservationDAO;
import Modeles.Bus;
import Modeles.Passager;
import Modeles.Reservation;
import Modeles.Voyage;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReservationLogique {

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final BusLogique busLogique = new BusLogique();

    public List<Reservation> getToutesLesReservations() {
        try {
            return reservationDAO.lister();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Inscrire un passager à un voyage (retourne null si succès, sinon le message d'erreur)
    public String inscrirePassager(Passager passager, Voyage voyage) {
        if (passager == null || voyage == null) {
            return "Veuillez sélectionner un passager et un voyage.";
        }

        try {
            // 1. Contrainte PRIMARY KEY (num, codevoyage) : pas de doublon
            if (reservationDAO.existe(passager.getNum(), voyage.getCodevoyage())) {
                return "Ce passager est déjà inscrit sur le voyage #" + voyage.getCodevoyage() + ".";
            }

            // 2. Règle métier : pas deux voyages le même jour à la même heure ou sur un créneau qui se chevauche
            List<Reservation> existantes = reservationDAO.lister();
            String erreurConflit = verifierConflitHoraire(passager, voyage, existantes);
            if (erreurConflit != null) {
                return erreurConflit;
            }

            // 3. Vérifier la capacité maximale du bus affecté au voyage
            int capaciteBus = getCapaciteBus(voyage.getMatricule());
            if (capaciteBus > 0 && voyage.getNbpersonneInscrite() >= capaciteBus) {
                return "Ce voyage est complet (" + capaciteBus + "/" + capaciteBus + " places occupées).";
            }

            // 4. Enregistrer en base (transaction Effectuer + incrément Voyage)
            reservationDAO.ajouter(passager.getNum(), voyage.getCodevoyage());
            voyage.setNbpersonneInscrite(voyage.getNbpersonneInscrite() + 1);
            return null; // Succès

        } catch (SQLException e) {
            e.printStackTrace();
            return e.getMessage() != null ? e.getMessage() : "Erreur lors de l'enregistrement de la réservation.";
        }
    }

    private String verifierConflitHoraire(Passager passager, Voyage nouveauVoyage, List<Reservation> existantes) {
        if (nouveauVoyage.getDatedepart() == null) {
            return null;
        }

        LocalDate dateNouv = nouveauVoyage.getDatedepart().toLocalDate();
        LocalTime heureDebutNouv = nouveauVoyage.getHeuredepart() != null
                ? nouveauVoyage.getHeuredepart().toLocalTime()
                : LocalTime.of(8, 0);
        LocalDateTime debutNouv = LocalDateTime.of(dateNouv, heureDebutNouv);
        LocalDateTime finNouv = debutNouv.plusHours(nouveauVoyage.getDuree());

        for (Reservation r : existantes) {
            if (r.getNumPassager() == passager.getNum()) {
                Voyage vExistant = r.getVoyage();
                if (vExistant != null && vExistant.getDatedepart() != null) {
                    LocalDate dateEx = vExistant.getDatedepart().toLocalDate();
                    LocalTime heureDebutEx = vExistant.getHeuredepart() != null
                            ? vExistant.getHeuredepart().toLocalTime()
                            : LocalTime.of(8, 0);
                    LocalDateTime debutEx = LocalDateTime.of(dateEx, heureDebutEx);
                    LocalDateTime finEx = debutEx.plusHours(vExistant.getDuree());

                    boolean chevauchement = debutNouv.isBefore(finEx) && finNouv.isAfter(debutEx);
                    if (debutNouv.equals(debutEx) || chevauchement) {
                        return "Conflit horaire : ce passager a déjà réservé le voyage #" + vExistant.getCodevoyage()
                                + " le " + dateEx + " à " + heureDebutEx
                                + " (durée " + vExistant.getDuree() + "h).";
                    }
                }
            }
        }
        return null;
    }

    // Annuler une réservation en base et décrémenter le nombre d'inscrits du voyage
    public boolean annulerReservation(Reservation reservation) {
        if (reservation == null) return false;
        try {
            reservationDAO.supprimer(reservation.getNumPassager(), reservation.getCodeVoyage());
            Voyage v = reservation.getVoyage();
            if (v != null && v.getNbpersonneInscrite() > 0) {
                v.setNbpersonneInscrite(v.getNbpersonneInscrite() - 1);
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Recherche rapide par passager, téléphone, code voyage ou matricule bus
    public List<Reservation> rechercherReservations(String requete) {
        List<Reservation> toutes = getToutesLesReservations();
        if (requete == null || requete.trim().isEmpty()) {
            return toutes;
        }
        String r = requete.trim().toLowerCase();
        return toutes.stream()
                .filter(res -> String.valueOf(res.getNumPassager()).contains(r)
                        || (res.getNomPassager() != null && res.getNomPassager().toLowerCase().contains(r))
                        || (res.getTelephonePassager() != null && res.getTelephonePassager().toLowerCase().contains(r))
                        || String.valueOf(res.getCodeVoyage()).contains(r)
                        || (res.getMatriculeBus() != null && res.getMatriculeBus().toLowerCase().contains(r)))
                .collect(Collectors.toList());
    }

    private int getCapaciteBus(String matricule) {
        for (Bus b : busLogique.getTousLesBus()) {
            if (b.getMatricule().equalsIgnoreCase(matricule)) {
                return b.getNbplaces();
            }
        }
        return -1;
    }
}