package Modeles;

public class Bus {
    private String matricule;
    private String marque;
    private String modele;
    private int nbplaces;
    private String etat;

    public Bus(String matricule, String marque, String modele, int nbplaces, String etat) {
        this.matricule = matricule;
        this.marque = marque;
        this.modele = modele;
        this.nbplaces = nbplaces;
        this.etat = etat;
    }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public int getNbplaces() { return nbplaces; }
    public void setNbplaces(int nbplaces) { this.nbplaces = nbplaces; }

    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }

    @Override
    public String toString() {
        return matricule + " - " + marque + " " + modele + " (" + nbplaces + " places)";
    }
}