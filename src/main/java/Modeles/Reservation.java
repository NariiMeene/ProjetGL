package Modeles;

import java.time.LocalDate;

public class Reservation {
    private Passager passager;
    private Voyage voyage;

    public Reservation(Passager passager, Voyage voyage) {
        this.passager = passager;
        this.voyage = voyage;
    }

    public Passager getPassager() { return passager; }
    public void setPassager(Passager passager) { this.passager = passager; }
    public Voyage getVoyage() { return voyage; }
    public void setVoyage(Voyage voyage) { this.voyage = voyage; }

    
    // Getters pratiques pour l'affichage direct dans le TableView (jointures)
    public int getNumPassager() {return passager.getNum(); }
    public String getNomPassager() {return passager.getNom() + " " + passager.getPrenom();}
    public String getTelephonePassager() {return passager.getTelephone();}
    public int getCodeVoyage() {return voyage.getCodevoyage();}
    public LocalDate getDateDepart() {return voyage.getDateDepart(); }
    public String getMatriculeBus() {return voyage.getMatricule();}
    public double getPrixVoyage() { return voyage.getPrix();}
}