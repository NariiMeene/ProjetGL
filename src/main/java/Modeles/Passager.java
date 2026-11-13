package Modeles;

public class Passager {
    private String id;
    private String nom;
    private String prenom;
    private String telephone;
    private String numeroPieceIdentite;

    public Passager(String id, String nom, String prenom, String telephone, String numeroPieceIdentite) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.numeroPieceIdentite = numeroPieceIdentite;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public String getNumeroPieceIdentite() { return numeroPieceIdentite; }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    @Override
    public String toString() {
        return getNomComplet() + " (" + telephone + ")";
    }
}