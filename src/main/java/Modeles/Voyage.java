package Modeles;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Voyage {
    private int codevoyage;
    private LocalDate dateDepart;
    private LocalTime heureDepart;
    private int duree;
    private double prix;
    private int nbpersonneInscrite;
    private String matricule;
    private List<Destination> destinations = new ArrayList<>();

    public Voyage(int codevoyage, LocalDate dateDepart, LocalTime heureDepart, int duree, double prix, int nbpersonneInscrite, String matricule) {
        this.codevoyage = codevoyage;
        this.dateDepart = dateDepart;
        this.heureDepart = heureDepart;
        this.duree = duree;
        this.prix = prix;
        this.nbpersonneInscrite = nbpersonneInscrite;
        this.matricule = matricule;
    }

    // Constructeur secondaire conservé pour compatibilité si appelé ailleurs
    public Voyage(int codevoyage, int codeDestination, LocalDate dateDepart, LocalTime heureDepart, int duree, double prix, int nbpersonneInscrite, String matricule) {
        this(codevoyage, dateDepart, heureDepart, duree, prix, nbpersonneInscrite, matricule);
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

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public List<Destination> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<Destination> destinations) {
        this.destinations = destinations != null ? destinations : new ArrayList<>();
    }

    public void ajouterDestination(Destination destination) {
        if (destination != null && destinations.stream().noneMatch(d -> d.getCode() == destination.getCode())) {
            destinations.add(destination);
        }
    }

    public String getCodeDest() {
        if (destinations == null || destinations.isEmpty()) {
            return "-";
        }
        return destinations.stream()
                .map(d -> String.valueOf(d.getCode()))
                .collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return "Voyage #" + codevoyage + " (" + dateDepart + " - " + prix + " DA - Bus " + matricule + ")";
    }
}