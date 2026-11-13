package Modeles;

public class Voyage {
    private String id;
    private String villeDepart;
    private String villeArrivee;
    private String date;
    private String heure;
    private double prix;
    private int placesDisponibles;

    public Voyage(String id, String villeDepart, String villeArrivee, String date, String heure, double prix, int placesDisponibles) {
        this.id = id;
        this.villeDepart = villeDepart;
        this.villeArrivee = villeArrivee;
        this.date = date;
        this.heure = heure;
        this.prix = prix;
        this.placesDisponibles = placesDisponibles;
    }

    public String getId() { return id; }
    public String getVilleDepart() { return villeDepart; }
    public String getVilleArrivee() { return villeArrivee; }
    public String getDate() { return date; }
    public String getHeure() { return heure; }
    public double getPrix() { return prix; }
    public int getPlacesDisponibles() { return placesDisponibles; }

    public void setPlacesDisponibles(int placesDisponibles) {
        this.placesDisponibles = placesDisponibles;
    }
}