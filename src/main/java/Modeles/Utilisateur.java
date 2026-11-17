package Modeles;

public class Utilisateur {
    private int id;
    private String nomUtilisateur; // Correspond à "login" en BDD
    private String motDePasse;     // Correspond à "motdepasse" en BDD
    private String nomComplet;
    private String role;           // "CLIENT" ou "ADMIN"

    // Constructeur vide
    public Utilisateur() {}

    // Ton constructeur (Frontend / JavaFX)
    public Utilisateur(String nomUtilisateur, String motDePasse, String nomComplet, String role) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.nomComplet = nomComplet;
        this.role = role;
    }

    // Constructeur de ta binôme (Base de données / DAO)
    public Utilisateur(int id, String login, String motdepasse, String role) {
        this.id = id;
        this.nomUtilisateur = login;
        this.motDePasse = motdepasse;
        this.nomComplet = login; // Valeur par défaut si non stocké en BDD
        this.role = role;
    }

    // --- Tes Getters & Setters ---
    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    // --- Alias compatibles avec le code et le DAO de ta binôme ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLogin() { return nomUtilisateur; }
    public void setLogin(String login) { this.nomUtilisateur = login; }

    public String getMotdepasse() { return motDePasse; }
    public void setMotdepasse(String motdepasse) { this.motDePasse = motdepasse; }

    @Override
    public String toString() {
        return nomComplet + " (" + role + ")";
    }
}