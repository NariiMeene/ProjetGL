package Modeles;

public class Utilisateur {
    private int id;
    private String login;          // colonne "login" en BDD
    private String motDePasse;     // colonne "motdepasse" en BDD
    private String nomComplet;
    private String role;           // "ADMIN" ou "AGENT"

    public Utilisateur(int id, String login, String motDePasse, String role) {
        this.id = id;
        this.login = login;
        this.motDePasse = motDePasse;
        this.nomComplet = login; // le nom complet n'est pas stocké en BDD : on affiche le login
        this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() {
        return nomComplet + " (" + role + ")";
    }
}