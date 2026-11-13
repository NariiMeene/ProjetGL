package Modeles;

public class Passager {
    private int num;
    private String nom;
    private String prenom;
    private String adresse;
    private String telephone;

    public Passager(int num, String nom, String prenom, String adresse, String telephone) {
        this.num = num;
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.telephone = telephone;
    }

    public int getNum() { return num; }
    public void setNum(int num) { this.num = num; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getNomComplet() {
        return nom + " " + prenom;
    }
    
    @Override
    public String toString() {
        return "#" + num + " - " + nom + " " + prenom + " (" + telephone + ")";
    }
}