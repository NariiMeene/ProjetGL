package Logique;

import DAO.ReservationDAO;
import DAO.VoyageDAO;
import Modeles.Bus;
import Modeles.Destination;
import Modeles.Voyage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class VoyageLogique {

    private static final Logger LOGGER = Logger.getLogger(VoyageLogique.class.getName());

    private final VoyageDAO voyageDAO = new VoyageDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final BusLogique busLogique = new BusLogique();

    public List<Voyage> getTousLesVoyages() {
        try {
            return voyageDAO.lister();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de lister les voyages", e);
            return new ArrayList<>();
        }
    }

    public List<Voyage> getVoyagesDisponibles() {
        return getTousLesVoyages().stream()
                .filter(Voyage::estDisponible)
                .collect(Collectors.toList());
    }

    // Vérifie si le bus est disponible sur le créneau [dateDepart + heureDepart, + duree]
    public boolean estBusDisponible(String matricule, LocalDate dateDepart, LocalTime heureDepart, int duree) {
        return estBusDisponible(matricule, dateDepart, heureDepart, duree, 0);
    }

    // Même vérification en ignorant un voyage (modification : un voyage ne bloque pas son propre créneau ; 0 = aucun)
    public boolean estBusDisponible(String matricule, LocalDate dateDepart, LocalTime heureDepart, int duree,
                                    int codeVoyageAIgnorer) {
        if (matricule == null || dateDepart == null || heureDepart == null || duree <= 0) {
            return false;
        }
        LocalDateTime debutNouv = LocalDateTime.of(dateDepart, heureDepart);
        LocalDateTime finNouv = debutNouv.plusDays(duree);

        try {
            for (Voyage v : voyageDAO.listerParBus(matricule.trim())) {
                if (v.getCodevoyage() == codeVoyageAIgnorer) {
                    continue; // le voyage en cours de modification ne bloque pas son propre créneau
                }
                if (v.getDebut() != null
                        && Voyage.creneauxSeChevauchent(debutNouv, finNouv, v.getDebut(), v.getFin())) {
                    return false; // Le bus est déjà en voyage sur ce créneau
                }
            }
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de vérifier la disponibilité du bus " + matricule, e);
            return false;
        }
    }

    public List<Voyage> rechercherVoyages(String requete) {
        List<Voyage> tous = getTousLesVoyages();
        if (requete == null || requete.trim().isEmpty()) {
            return tous;
        }
        String r = requete.trim().toLowerCase();

        return tous.stream()
                .filter(v -> String.valueOf(v.getCodevoyage()).contains(r)
                        || v.getNomsVilles().toLowerCase().contains(r)
                        || (v.getDateDepart() != null && v.getDateDepart().toString().contains(r))
                        || (v.getHeureDepart() != null && v.getHeureDepart().toString().contains(r))
                        || (v.getMatricule() != null && v.getMatricule().toLowerCase().contains(r)))
                .collect(Collectors.toList());
    }

    // Ajoute un voyage (retourne null si succès, sinon le message d'erreur)
    public String ajouterVoyage(LocalDate dateDepart, LocalTime heureDepart, int duree, double prix,
                                String matricule, List<Destination> destinations) {
        if (!AuthentificationLogique.estAdminConnecte()) {
            return "Accès refusé : action réservée à l'administrateur.";
        }
        if (dateDepart == null || heureDepart == null || duree <= 0 || prix < 0
                || matricule == null || matricule.trim().isEmpty()
                || destinations == null || destinations.isEmpty()) {
            return "Veuillez remplir correctement tous les champs du voyage.";
        }
        // Règle métier : le bus doit exister et être en service (pas de voyage sur un bus en maintenance)
        Bus bus = busLogique.trouverBus(matricule);
        if (bus == null) {
            return "Le bus " + matricule.trim() + " est introuvable.";
        }
        if (!"En service".equalsIgnoreCase(bus.getEtat())) {
            return "Le bus " + bus.getMatricule() + " est en maintenance : il ne peut pas recevoir de voyage.";
        }
        // Règle métier : pas de voyage dans le passé
        if (LocalDateTime.of(dateDepart, heureDepart).isBefore(LocalDateTime.now())) {
            return "La date et l'heure de départ sont déjà passées : impossible de créer ce voyage.";
        }
        if (!estBusDisponible(bus.getMatricule(), dateDepart, heureDepart, duree)) {
            return "Le bus " + bus.getMatricule() + " est déjà affecté à un autre voyage sur ce créneau horaire.";
        }

        try {
            Voyage nouveauVoyage = new Voyage(0, dateDepart, heureDepart, duree, prix, 0, bus);
            List<Integer> codesDestinations = destinations.stream()
                    .map(Destination::getCode)
                    .collect(Collectors.toList());

            return voyageDAO.ajouter(nouveauVoyage, codesDestinations) > 0
                    ? null
                    : "Échec de l'enregistrement du voyage.";
        } catch (VoyageDAO.BusIndisponibleException e) {
            // Refus métier détecté dans la transaction (bus introuvable ou créneau pris entre-temps)
            return e.getMessage();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible d'enregistrer le voyage", e);
            return "Échec de l'enregistrement du voyage en base de données.";
        }
    }

    // Modifie un voyage à venir (retourne null si succès, sinon le message d'erreur).
    // Un voyage déjà parti (en cours ou terminé) ne peut plus être modifié.
    // L'objet voyage n'est modifié qu'une fois l'enregistrement réussi.
    public String modifierVoyage(Voyage voyage, LocalDate dateDepart, LocalTime heureDepart, int duree, double prix,
                                 String matricule, List<Destination> destinations) {
        if (!AuthentificationLogique.estAdminConnecte()) {
            return "Accès refusé : action réservée à l'administrateur.";
        }
        if (voyage == null) {
            return "Aucun voyage sélectionné.";
        }
        // Règle métier : on ne modifie pas un voyage déjà parti
        if (voyage.estParti()) {
            return "Le voyage #" + voyage.getCodevoyage() + " est déjà parti : il ne peut plus être modifié.";
        }
        if (dateDepart == null || heureDepart == null || duree <= 0 || prix < 0
                || matricule == null || matricule.trim().isEmpty()
                || destinations == null || destinations.isEmpty()) {
            return "Veuillez remplir correctement tous les champs du voyage.";
        }
        // Règle métier : le bus doit exister et être en service
        Bus bus = busLogique.trouverBus(matricule);
        if (bus == null) {
            return "Le bus " + matricule.trim() + " est introuvable.";
        }
        if (!"En service".equalsIgnoreCase(bus.getEtat())) {
            return "Le bus " + bus.getMatricule() + " est en maintenance : il ne peut pas recevoir de voyage.";
        }
        // Règle métier : pas de voyage dans le passé
        if (LocalDateTime.of(dateDepart, heureDepart).isBefore(LocalDateTime.now())) {
            return "La date et l'heure de départ sont déjà passées : impossible de déplacer ce voyage dans le passé.";
        }
        if (!estBusDisponible(bus.getMatricule(), dateDepart, heureDepart, duree, voyage.getCodevoyage())) {
            return "Le bus " + bus.getMatricule() + " est déjà affecté à un autre voyage sur ce créneau horaire.";
        }

        try {
            Voyage modifie = new Voyage(voyage.getCodevoyage(), dateDepart, heureDepart, duree, prix,
                    voyage.getNbpersonneInscrite(), bus);
            List<Integer> codesDestinations = destinations.stream()
                    .map(Destination::getCode)
                    .collect(Collectors.toList());

            // La capacité du bus et les conflits horaires des passagers inscrits sont contrôlés par le DAO
            voyageDAO.modifier(modifie, codesDestinations);

            voyage.setDateDepart(dateDepart);
            voyage.setHeureDepart(heureDepart);
            voyage.setDuree(duree);
            voyage.setPrix(prix);
            voyage.setBus(bus);
            voyage.setDestinations(new ArrayList<>(destinations));
            return null;
        } catch (VoyageDAO.ModificationRefuseeException e) {
            // Refus métier détecté dans la transaction : le message est destiné à l'utilisateur
            return e.getMessage();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de modifier le voyage " + voyage.getCodevoyage(), e);
            return "Échec de la modification du voyage en base de données.";
        }
    }

    // Nombre de réservations d'un voyage
    public int compterReservations(int codeVoyage) {
        try {
            return reservationDAO.compterParVoyage(codeVoyage);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de compter les réservations du voyage " + codeVoyage, e);
            return 0;
        }
    }

    // Supprime un voyage (retourne null si succès, sinon le message d'erreur).
    // - voyage en cours (parti mais pas encore arrivé) : suppression refusée, des passagers sont en route ;
    // - voyage à venir ou terminé : suppression autorisée, les réservations du voyage sont supprimées avec lui
    //   (l'avertissement est fait par l'écran).
    public String supprimerVoyage(Voyage voyage) {
        if (!AuthentificationLogique.estAdminConnecte()) {
            return "Seul l'administrateur peut supprimer un voyage.";
        }
        if (voyage == null) {
            return "Aucun voyage sélectionné.";
        }
        if (voyage.estEnCours()) {
            return "Le voyage #" + voyage.getCodevoyage()
                    + " est en cours : il ne peut pas être supprimé avant son arrivée.";
        }
        try {
            voyageDAO.supprimer(voyage.getCodevoyage());
            return null; // Succès
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de supprimer le voyage " + voyage.getCodevoyage(), e);
            return "Impossible de supprimer ce voyage en base de données.";
        }
    }
}