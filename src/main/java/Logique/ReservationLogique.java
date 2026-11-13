package Logique;

import Modeles.Passager;
import Modeles.Reservation;
import Modeles.Voyage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReservationLogique {

    private static List<Reservation> listeReservations = new ArrayList<>();

    public List<Reservation> getToutesLesReservations() {
        return listeReservations;
    }

    // Inscrire un passager à un voyage (retourne null si succès, sinon le message d'erreur)
    public String inscrirePassager(Passager passager, Voyage voyage, int nbPlaces) {
        if (passager == null || voyage == null) {
            return "Veuillez sélectionner un passager et un voyage.";
        }
        if (nbPlaces <= 0) {
            return "Le nombre de places doit être supérieur à 0.";
        }
        if (voyage.getPlacesDisponibles() < nbPlaces) {
            return "Places insuffisantes (il ne reste que " + voyage.getPlacesDisponibles() + " place(s)).";
        }

        // Déduction automatique des places restantes sur le voyage
        voyage.setPlacesDisponibles(voyage.getPlacesDisponibles() - nbPlaces);

        String id = "RES-0" + (listeReservations.size() + 1);
        String aujourdhui = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        Reservation nouvelle = new Reservation(id, passager, voyage, nbPlaces, aujourdhui);
        listeReservations.add(nouvelle);
        return null; // Succès
    }

    // Annuler une réservation et restituer les places au voyage
    public void annulerReservation(Reservation reservation) {
        if (listeReservations.remove(reservation)) {
            Voyage v = reservation.getVoyage();
            v.setPlacesDisponibles(v.getPlacesDisponibles() + reservation.getNombrePlaces());
        }
    }
}