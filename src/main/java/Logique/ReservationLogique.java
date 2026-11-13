package Logique;

import Modeles.Bus;
import Modeles.Passager;
import Modeles.Reservation;
import Modeles.Voyage;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReservationLogique {

    private static List<Reservation> listeReservations = new ArrayList<>();
    private final BusLogique busLogique = new BusLogique();

    public List<Reservation> getToutesLesReservations() {
        return listeReservations;
    }

    // Inscrire un passager à un voyage (retourne null si succès, sinon le message d'erreur)
    public String inscrirePassager(Passager passager, Voyage voyage) {
        if (passager == null || voyage == null) {
            return "Veuillez sélectionner un passager et un voyage.";
        }

        // 1. Contrainte PRIMARY KEY (num, codevoyage) : pas de doublon
        for (Reservation r : listeReservations) {
            if (r.getNumPassager() == passager.getNum() && r.getCodeVoyage() == voyage.getCodevoyage()) {
                return "Ce passager est déjà inscrit sur le voyage #" + voyage.getCodevoyage() + ".";
            }
        }

        // 2. Règle métier : pas deux voyages le même jour à la même heure ou sur un créneau qui se chevauche
        String erreurConflit = verifierConflitHoraire(passager, voyage);
        if (erreurConflit != null) {
            return erreurConflit;
        }

        // 3. Vérifier la capacité maximale du bus affecté au voyage
        int capaciteBus = getCapaciteBus(voyage.getMatricule());
        if (capaciteBus > 0 && voyage.getNbpersonneInscrite() >= capaciteBus) {
            return "Ce voyage est complet (" + capaciteBus + "/" + capaciteBus + " places occupées).";
        }

        // 4. Incrémenter le compteur d'inscrits sur le voyage et enregistrer dans Effectuer
        voyage.setNbpersonneInscrite(voyage.getNbpersonneInscrite() + 1);
        listeReservations.add(new Reservation(passager, voyage));
        return null; // Succès
    }

    private String verifierConflitHoraire(Passager passager, Voyage nouveauVoyage) {
        if (nouveauVoyage.getDateDepart() == null) {
            return null;
        }

        LocalTime heureDebutNouv = nouveauVoyage.getHeureDepart() != null ? nouveauVoyage.getHeureDepart() : LocalTime.of(8, 0);
        LocalDateTime debutNouv = LocalDateTime.of(nouveauVoyage.getDateDepart(), heureDebutNouv);
        LocalDateTime finNouv = debutNouv.plusHours(nouveauVoyage.getDuree());

        for (Reservation r : listeReservations) {
            if (r.getNumPassager() == passager.getNum()) {
                Voyage vExistant = r.getVoyage();
                if (vExistant != null && vExistant.getDateDepart() != null) {
                    LocalTime heureDebutEx = vExistant.getHeureDepart() != null ? vExistant.getHeureDepart() : LocalTime.of(8, 0);
                    LocalDateTime debutEx = LocalDateTime.of(vExistant.getDateDepart(), heureDebutEx);
                    LocalDateTime finEx = debutEx.plusHours(vExistant.getDuree());

                    // Même heure de départ ou chevauchement de durée (ex: 08:00->12:00 et 10:30->18:30)
                    boolean chevauchement = debutNouv.isBefore(finEx) && finNouv.isAfter(debutEx);
                    if (debutNouv.equals(debutEx) || chevauchement) {
                        return "Conflit horaire : ce passager a déjà réservé le voyage #" + vExistant.getCodevoyage()
                                + " le " + vExistant.getDateDepart() + " à " + heureDebutEx
                                + " (durée " + vExistant.getDuree() + "h).";
                    }
                }
            }
        }
        return null;
    }

    // Annuler une réservation et décrémenter le nombre d'inscrits du voyage
    public void annulerReservation(Reservation reservation) {
        if (listeReservations.remove(reservation)) {
            Voyage v = reservation.getVoyage();
            if (v.getNbpersonneInscrite() > 0) {
                v.setNbpersonneInscrite(v.getNbpersonneInscrite() - 1);
            }
        }
    }

    // Recherche rapide par passager, téléphone, code voyage ou matricule bus
    public List<Reservation> rechercherReservations(String requete) {
        if (requete == null || requete.trim().isEmpty()) {
            return listeReservations;
        }
        String r = requete.trim().toLowerCase();
        return listeReservations.stream()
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