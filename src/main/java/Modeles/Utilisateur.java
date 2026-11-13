package Modeles;

public class Utilisateur {
    private String nomUtilisateur;
    private String motDePasse;
    private String nomComplet;
    private String role; // "CLIENT" ou "ADMIN"

    public Utilisateur(String nomUtilisateur, String motDePasse, String nomComplet, String role) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.nomComplet = nomComplet;
        this.role = role;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public String getRole() {
        return role;
    }
}