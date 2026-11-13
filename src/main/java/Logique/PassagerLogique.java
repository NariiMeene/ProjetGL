package Logique;

import Modeles.Passager;
import java.util.ArrayList;
import java.util.List;

public class PassagerLogique {

    private static List<Passager> listePassagers = new ArrayList<>();

    static {
        //Liste temporaire jusqu'a faire le backend(BDD)
        listePassagers.add(new Passager("PAS-01", "Benali", "Karim", "0550123456", "CNI-987654"));
        listePassagers.add(new Passager("PAS-02", "Khelifi", "Amira", "0661987654", "CNI-456123"));
        listePassagers.add(new Passager("PAS-03", "Mansouri", "Yacine", "0770456789", "PSP-789321"));
    }

    public List<Passager> getTousLesPassagers() {
        return listePassagers;
    }

    public List<Passager> rechercherPassagers(String requete) {
        List<Passager> resultats = new ArrayList<>();
        String q = requete.trim().toLowerCase();

        for (Passager p : listePassagers) {
            if (q.isEmpty()
                    || p.getNom().toLowerCase().contains(q)
                    || p.getPrenom().toLowerCase().contains(q)
                    || p.getTelephone().contains(q)
                    || p.getNumeroPieceIdentite().toLowerCase().contains(q)) {
                resultats.add(p);
            }
        }
        return resultats;
    }

    public void ajouterPassager(Passager nouveau) {
        listePassagers.add(nouveau);
    }

    public void supprimerPassager(Passager passager) {
        listePassagers.remove(passager);
    }
}