package model;

public class Destination {
    private int code;
    private String nomville;

    public Destination() {}

    public Destination(int code, String nomville) {
        this.code = code;
        this.nomville = nomville;
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getNomville() { return nomville; }
    public void setNomville(String nomville) { this.nomville = nomville; }
}