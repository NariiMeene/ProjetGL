package Modeles;

public class Bus {
    private String id;
    private String matricule;
    private String modele;
    private int capacite;
    private String etat; // ex: "En service", "Maintenance"

    public Bus(String id, String matricule, String modele, int capacite, String etat) {
        this.id = id;
        this.matricule = matricule;
        this.modele = modele;
        this.capacite = capacite;
        this.etat = etat;
    }

    public String getId() { return id; }
    public String getMatricule() { return matricule; }
    public String getModele() { return modele; }
    public int getCapacite() { return capacite; }
    public String getEtat() { return etat; }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    @Override
    public String toString() {
        return matricule + " - " + modele + " (" + capacite + " places)";
    }
}