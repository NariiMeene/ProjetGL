package Modeles;

import java.time.LocalDate;

public class Voyage {
    private int codevoyage;
    private LocalDate dateDepart;
    private int duree;
    private double prix;
    private int nbpersonneInscrite;
    private String matricule;

    public Voyage(int codevoyage, LocalDate dateDepart, int duree, double prix, int nbpersonneInscrite, String matricule) {
        this.codevoyage = codevoyage;
        this.dateDepart = dateDepart;
        this.duree = duree;
        this.prix = prix;
        this.nbpersonneInscrite = nbpersonneInscrite;
        this.matricule = matricule;
    }

    public int getCodevoyage() { return codevoyage; }
    public void setCodevoyage(int codevoyage) { this.codevoyage = codevoyage; }

    public LocalDate getDateDepart() { return dateDepart; }
    public void setDateDepart(LocalDate dateDepart) { this.dateDepart = dateDepart; }

    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public int getNbpersonneInscrite() { return nbpersonneInscrite; }
    public void setNbpersonneInscrite(int nbpersonneInscrite) { this.nbpersonneInscrite = nbpersonneInscrite; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    @Override
    public String toString() {
        return "Voyage #" + codevoyage + " (" + dateDepart + " - " + prix + " DA - Bus " + matricule + ")";
    }
}