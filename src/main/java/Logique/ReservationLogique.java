package Logique;

import DAO.ReservationDAO;
import Modeles.Bus;
import Modeles.Passager;
import Modeles.Reservation;
import Modeles.Voyage;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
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
        if (!AuthentificationLogique.estConnecte()) {
    return "Accès refusé : vous devez être connecté.";
}
        if (passager == null || voyage == null) {
            return "Veuillez sélectionner un passager et un voyage.";
        }

        try {
            // 0. Règle métier : on ne peut pas réserver un voyage déjà parti
            if (voyage.estParti()) {
                return "Ce voyage est déjà parti : la réservation est impossible.";
            }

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
           if (capaciteBus <= 0) {
                return "Réservation impossible : aucun bus valide n'est affecté à ce voyage.";
            }
           if (voyage.getNbpersonneInscrite() >= capaciteBus) {
                return "Ce voyage est complet (" + capaciteBus + "/" + capaciteBus + " places occupées).";
            }
            

            // 4. Enregistrer en base (transaction avec verrou sur le voyage : capacité revérifiée en base)
            reservationDAO.ajouter(passager.getNum(), voyage.getCodevoyage());
            int nbInscritsReel = reservationDAO.listerParVoyage(voyage.getCodevoyage()).size();
            voyage.setNbpersonneInscrite(nbInscritsReel);
            return null; // Succès

        } catch (ReservationDAO.ReservationRefuseeException e) {
            // Refus métier (voyage complet, introuvable...) : le message est destiné à l'utilisateur
            return e.getMessage();
        } catch (SQLIntegrityConstraintViolationException e) {
            e.printStackTrace();
            return "Réservation impossible : ce passager est déjà inscrit sur ce voyage, ou le passager/voyage n'existe plus.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Erreur lors de l'enregistrement de la réservation en base de données.";
        }
    }

    // Retourne un message d'erreur si le passager a déjà un voyage sur un créneau qui chevauche, sinon null
    private String verifierConflitHoraire(Passager passager, Voyage nouveauVoyage, List<Reservation> existantes) {
    for (Reservation r : existantes) {
        if (r.getNumPassager() != passager.getNum()) continue;
        Voyage vExistant = r.getVoyage();
        if (vExistant == null) continue;

        if (nouveauVoyage.chevauche(vExistant)) {
            String heure = (vExistant.getDebut() != null)
                    ? vExistant.getDebut().toLocalTime().toString()
                    : String.valueOf(vExistant.getHeureDepart());
            return "Conflit horaire : ce passager a déjà réservé le voyage #" + vExistant.getCodevoyage()
                    + " le " + vExistant.getDateDepart() + " à " + heure
                    + " (durée " + vExistant.getDuree() + " jour(s)).";
        }
    }
    return null;
}

    // Annuler une réservation (retourne null si succès, sinon le message d'erreur)
    public String annulerReservation(Reservation reservation) {
        if (!AuthentificationLogique.estConnecte()) {return "Accès refusé : vous devez être connecté.";}
        if (reservation == null) return "Aucune réservation sélectionnée.";

        // Règle métier : on ne peut pas annuler la réservation d'un voyage déjà parti
        if (reservation.getVoyage() != null && reservation.getVoyage().estParti()) {
            return "Ce voyage est déjà parti : la réservation ne peut plus être annulée.";
        }

        try {
            reservationDAO.supprimer(reservation.getNumPassager(), reservation.getCodeVoyage());
             Voyage v = reservation.getVoyage();
            if (v != null) {
            int nbInscritsReel = reservationDAO.listerParVoyage(v.getCodevoyage()).size();
             v.setNbpersonneInscrite(nbInscritsReel);
}
            return null; // Succès
        } catch (SQLException e) {
            e.printStackTrace();
            return "Impossible d'annuler cette réservation en base de données.";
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
    if (matricule == null || matricule.trim().isEmpty()) {
        return -1;
    }
    for (Bus b : busLogique.getTousLesBus()) {
        if (b.getMatricule() != null && b.getMatricule().equalsIgnoreCase(matricule.trim())) {
            return b.getNbplaces();
        }
    }
    return -1;
}
}