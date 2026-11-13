package Modeles;

public class Reservation {
    private String id;
    private Passager passager;
    private Voyage voyage;
    private int nombrePlaces;
    private double montantTotal;
    private String dateReservation;

    public Reservation(String id, Passager passager, Voyage voyage, int nombrePlaces, String dateReservation) {
        this.id = id;
        this.passager = passager;
        this.voyage = voyage;
        this.nombrePlaces = nombrePlaces;
        this.montantTotal = voyage.getPrix() * nombrePlaces;
        this.dateReservation = dateReservation;
    }

    public String getId() { return id; }
    public Passager getPassager() { return passager; }
    public Voyage getVoyage() { return voyage; }
    public int getNombrePlaces() { return nombrePlaces; }
    public double getMontantTotal() { return montantTotal; }
    public String getDateReservation() { return dateReservation; }

    // Getters pratiques pour l'affichage direct dans le TableView
    public String getNomPassager() {
        return passager.getNomComplet();
    }

    public String getTrajetInfo() {
        return voyage.getVilleDepart() + " → " + voyage.getVilleArrivee() + " (" + voyage.getDate() + " à " + voyage.getHeure() + ")";
    }
}