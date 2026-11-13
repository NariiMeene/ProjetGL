package Logique;

import Modeles.Destination;
import java.util.ArrayList;
import java.util.List;

public class DestinationLogique {

    private static List<Destination> listeDestinations = new ArrayList<>();

    static {
        listeDestinations.add(new Destination("DST-01", "Béjaïa", "06 - Béjaïa", "Gare Routière Nouvelle Ville"));
        listeDestinations.add(new Destination("DST-02", "Alger", "16 - Alger", "Gare Routière Caroubier"));
        listeDestinations.add(new Destination("DST-03", "Oran", "31 - Oran", "Gare Routière El Bahia"));
        listeDestinations.add(new Destination("DST-04", "Constantine", "25 - Constantine", "Gare Routière Sahraoui"));
        listeDestinations.add(new Destination("DST-05", "Sétif", "19 - Sétif", "Gare Routière El Hidhab"));
    }

    public List<Destination> getToutesLesDestinations() {
        return listeDestinations;
    }

    public boolean ajouterDestination(Destination nouvelle) {
        if (estGerant()) {
            listeDestinations.add(nouvelle);
            return true;
        }
        return false;
    }

    public boolean supprimerDestination(Destination destination) {
        if (estGerant()) {
            return listeDestinations.remove(destination);
        }
        return false;
    }

    private boolean estGerant() {
        return AuthentificationLogique.utilisateurConnecte != null
                && "ADMIN".equals(AuthentificationLogique.utilisateurConnecte.getRole());
    }
}