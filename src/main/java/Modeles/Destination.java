package Modeles;

public class Destination {
    private String id;
    private String ville;
    private String wilaya;
    private String gareRoutiere;

    public Destination(String id, String ville, String wilaya, String gareRoutiere) {
        this.id = id;
        this.ville = ville;
        this.wilaya = wilaya;
        this.gareRoutiere = gareRoutiere;
    }

    public String getId() { return id; }
    public String getVille() { return ville; }
    public String getWilaya() { return wilaya; }
    public String getGareRoutiere() { return gareRoutiere; }

    @Override
    public String toString() {
        return ville + " (" + gareRoutiere + ")";
    }
}