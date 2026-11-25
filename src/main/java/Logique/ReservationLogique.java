package Logique;

import DAO.ReservationDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import Modeles.Passager;
import Modeles.Reservation;
import Modeles.Voyage;

public class ReservationLogique {

    private static final Logger LOGGER = Logger.getLogger(ReservationLogique.class.getName());

    private final ReservationDAO reservationDAO = new ReservationDAO();

    public List<Reservation> getToutesLesReservations() {
        try {
            return reservationDAO.lister();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de lister les réservations", e);
            return new ArrayList<>();
        }
    }

    // Inscrire un passager à un voyage (retourne null si succès, sinon le message d'erreur).
    // Le conflit horaire et la capacité du bus sont contrôlés par le DAO, dans la transaction d'inscription.
    public String inscrirePassager(Passager passager, Voyage voyage) {
        if (!AuthentificationLogique.estConnecte()) {
            return "Accès refusé : vous devez être connecté.";
        }
        if (passager == null || voyage == null) {
            return "Veuillez sélectionner un passager et un voyage.";
        }

        // Règle métier : on ne peut pas réserver un voyage déjà parti
        if (voyage.estParti()) {
            return "Ce voyage est déjà parti : la réservation est impossible.";
        }

        try {
            // Pas de doublon (clé primaire num + codevoyage)
            if (reservationDAO.existe(passager.getNum(), voyage.getCodevoyage())) {
                return "Ce passager est déjà inscrit sur le voyage #" + voyage.getCodevoyage() + ".";
            }

            reservationDAO.ajouter(passager.getNum(), voyage.getCodevoyage());
            voyage.setNbpersonneInscrite(reservationDAO.compterParVoyage(voyage.getCodevoyage()));
            return null;

        } catch (ReservationDAO.ReservationRefuseeException e) {
            // Refus métier (complet, conflit horaire, introuvable...) : le message est destiné à l'utilisateur
            return e.getMessage();
        } catch (SQLIntegrityConstraintViolationException e) {
            LOGGER.log(Level.WARNING, "Contrainte d'intégrité lors de la réservation", e);
            return "Réservation impossible : ce passager est déjà inscrit sur ce voyage, ou le passager/voyage n'existe plus.";
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible d'enregistrer la réservation", e);
            return "Erreur lors de l'enregistrement de la réservation en base de données.";
        }
    }

    // Annuler une réservation (retourne null si succès, sinon le message d'erreur)
    public String annulerReservation(Reservation reservation) {
        if (!AuthentificationLogique.estConnecte()) {
            return "Accès refusé : vous devez être connecté.";
        }
        if (reservation == null) return "Aucune réservation sélectionnée.";

        // Règle métier : on ne peut pas annuler la réservation d'un voyage déjà parti
        if (reservation.getVoyage() != null && reservation.getVoyage().estParti()) {
            return "Ce voyage est déjà parti : la réservation ne peut plus être annulée.";
        }

        try {
            reservationDAO.supprimer(reservation.getNumPassager(), reservation.getCodeVoyage());
            Voyage v = reservation.getVoyage();
            if (v != null) {
                v.setNbpersonneInscrite(reservationDAO.compterParVoyage(v.getCodevoyage()));
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible d'annuler la réservation", e);
            return "Impossible d'annuler cette réservation en base de données.";
        }
    }

    // Change le voyage d'une réservation (retourne null si succès, sinon le message d'erreur).
    // Les contrôles (doublon, conflit horaire, capacité) sont faits par le DAO, dans la transaction.
    public String modifierReservation(Reservation reservation, Voyage nouveauVoyage) {
        if (!AuthentificationLogique.estConnecte()) {
            return "Accès refusé : vous devez être connecté.";
        }
        if (reservation == null) return "Aucune réservation sélectionnée.";
        if (nouveauVoyage == null) return "Veuillez sélectionner le nouveau voyage.";

        // Règle métier : on ne modifie pas la réservation d'un voyage déjà parti
        if (reservation.getVoyage() != null && reservation.getVoyage().estParti()) {
            return "Ce voyage est déjà parti : la réservation ne peut plus être modifiée.";
        }
        // Règle métier : on ne peut pas passer sur un voyage déjà parti
        if (nouveauVoyage.estParti()) {
            return "Le nouveau voyage est déjà parti : la réservation est impossible.";
        }
        if (nouveauVoyage.getCodevoyage() == reservation.getCodeVoyage()) {
            return "Veuillez choisir un voyage différent de l'actuel.";
        }

        try {
            reservationDAO.modifier(reservation.getNumPassager(), reservation.getCodeVoyage(),
                    nouveauVoyage.getCodevoyage());
            reservation.setVoyage(nouveauVoyage);
            nouveauVoyage.setNbpersonneInscrite(reservationDAO.compterParVoyage(nouveauVoyage.getCodevoyage()));
            return null;
        } catch (ReservationDAO.ReservationRefuseeException e) {
            // Refus métier (complet, conflit horaire, doublon...) : le message est destiné à l'utilisateur
            return e.getMessage();
        } catch (SQLIntegrityConstraintViolationException e) {
            LOGGER.log(Level.WARNING, "Contrainte d'intégrité lors de la modification de la réservation", e);
            return "Modification impossible : ce passager est déjà inscrit sur ce voyage, ou le voyage n'existe plus.";
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de modifier la réservation", e);
            return "Impossible de modifier cette réservation en base de données.";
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
}