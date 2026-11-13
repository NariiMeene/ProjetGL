package Modeles;

public class Destination {
    private int code;
    private String nomVille;

    public Destination(int code, String nomVille) {
        this.code = code;
        this.nomVille = nomVille;
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getNomVille() { return nomVille; }
    public void setNomVille(String nomVille) { this.nomVille = nomVille; }

    @Override
    public String toString() {
        return code + " - " + nomVille;
    }
}