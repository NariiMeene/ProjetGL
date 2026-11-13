package Logique;

import Modeles.Destination;
import java.util.ArrayList;
import java.util.List;

public class DestinationLogique {

    private static List<Destination> listeDestinations = new ArrayList<>();
    private static int compteurCode = 1;

    static {
        // Données temporaires alignées sur la BDD (code auto-incrémenté)
        listeDestinations.add(new Destination(compteurCode++, "Alger"));
        listeDestinations.add(new Destination(compteurCode++, "Béjaïa"));
        listeDestinations.add(new Destination(compteurCode++, "Oran"));
        listeDestinations.add(new Destination(compteurCode++, "Constantine"));
    }

    public List<Destination> getToutesLesDestinations() {
        return listeDestinations;
    }

    public boolean ajouterDestination(String nomVille) {
        if (nomVille == null || nomVille.trim().isEmpty()) {
            return false;
        }
        String villePropre = nomVille.trim();
        for (Destination d : listeDestinations) {
            if (d.getNomVille().equalsIgnoreCase(villePropre)) {
                return false; // Évite les doublons de ville
            }
        }
        listeDestinations.add(new Destination(compteurCode++, villePropre));
        return true;
    }

    public void supprimerDestination(Destination destination) {
        listeDestinations.remove(destination);
    }
}