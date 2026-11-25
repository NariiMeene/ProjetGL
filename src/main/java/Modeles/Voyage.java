package Modeles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Voyage {
    // Heure de départ utilisée quand elle n'est pas renseignée
    public static final LocalTime HEURE_DEFAUT = LocalTime.of(8, 0);

    private int codevoyage;
    private LocalDate dateDepart;
    private LocalTime heureDepart;
    private int duree;
    private double prix;
    private int nbpersonneInscrite;
    private Bus bus;
    private List<Destination> destinations = new ArrayList<>();

    public Voyage(int codevoyage, LocalDate dateDepart, LocalTime heureDepart, int duree,
                  double prix, int nbpersonneInscrite, Bus bus) {
        this.codevoyage = codevoyage;
        this.dateDepart = dateDepart;
        this.heureDepart = heureDepart;
        this.duree = duree;
        this.prix = prix;
        this.nbpersonneInscrite = nbpersonneInscrite;
        this.bus = bus;
    }

    public int calculerPlaceDisponible() {
        if (bus == null) return 0;
        return bus.getNbplaces() - nbpersonneInscrite;
    }

    public boolean verifierDisponibilite() {
        return calculerPlaceDisponible() > 0;
    }

    // --- Règles de dates (source unique pour tout le projet) ---

    // Date + heure de départ (null si la date n'est pas renseignée)
    public LocalDateTime getDebut() {
        if (dateDepart == null) return null;
        return LocalDateTime.of(dateDepart, heureDepart != null ? heureDepart : HEURE_DEFAUT);
    }

    // Date + heure d'arrivée = départ + durée (en jours)
    public LocalDateTime getFin() {
        LocalDateTime debut = getDebut();
        return debut == null ? null : debut.plusDays(duree);
    }

    // Vrai si la date + heure de départ sont déjà passées
    public boolean estParti() {
        LocalDateTime debut = getDebut();
        return debut != null && debut.isBefore(LocalDateTime.now());
    }

    // Vrai si le voyage est terminé (date + heure d'arrivée dépassées)
    public boolean estTermine() {
        LocalDateTime fin = getFin();
        return fin != null && fin.isBefore(LocalDateTime.now());
    }

    // Vrai si le voyage est parti mais pas encore arrivé
    public boolean estEnCours() {
        return estParti() && !estTermine();
    }

    // Voyage "disponible" (définition unique) : pas encore parti ET au moins une place libre
    public boolean estDisponible() {
        return !estParti() && verifierDisponibilite();
    }

    // Vrai si le créneau de ce voyage chevauche celui de l'autre voyage
    public boolean chevauche(Voyage autre) {
        if (autre == null || getDebut() == null || autre.getDebut() == null) return false;
        return creneauxSeChevauchent(getDebut(), getFin(), autre.getDebut(), autre.getFin());
    }

    // Chevauchement de deux créneaux (débuts identiques = conflit)
    public static boolean creneauxSeChevauchent(LocalDateTime debut1, LocalDateTime fin1,
                                                LocalDateTime debut2, LocalDateTime fin2) {
        return debut1.equals(debut2) || (debut1.isBefore(fin2) && fin1.isAfter(debut2));
    }

    public int getCodevoyage() { return codevoyage; }
    public void setCodevoyage(int codevoyage) { this.codevoyage = codevoyage; }

    public LocalDate getDateDepart() { return dateDepart; }
    public void setDateDepart(LocalDate dateDepart) { this.dateDepart = dateDepart; }

    public LocalTime getHeureDepart() { return heureDepart; }
    public void setHeureDepart(LocalTime heureDepart) { this.heureDepart = heureDepart; }

    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public int getNbpersonneInscrite() { return nbpersonneInscrite; }
    public void setNbpersonneInscrite(int nbpersonneInscrite) { this.nbpersonneInscrite = nbpersonneInscrite; }

    // Le matricule vient uniquement du bus (une seule source de vérité)
    public String getMatricule() { return bus != null ? bus.getMatricule() : null; }

    public Bus getBus() { return bus; }
    public void setBus(Bus bus) { this.bus = bus; }

    public List<Destination> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<Destination> destinations) {
        this.destinations = destinations != null ? destinations : new ArrayList<>();
    }

    public String getCodeDest() {
        if (destinations == null || destinations.isEmpty()) {
            return "-";
        }
        return destinations.stream()
                .map(d -> String.valueOf(d.getCode()))
                .collect(Collectors.joining(", "));
    }

    // Noms des villes du voyage (pour l'affichage et la recherche)
    public String getNomsVilles() {
        if (destinations == null || destinations.isEmpty()) {
            return "-";
        }
        return destinations.stream()
                .map(Destination::getNomVille)
                .collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return "Voyage #" + codevoyage + " (" + dateDepart + " - " + prix + " DA - Bus " + getMatricule() + ")";
    }
}