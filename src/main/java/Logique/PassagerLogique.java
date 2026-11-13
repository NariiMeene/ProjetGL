package Logique;

import Modeles.Passager;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PassagerLogique {

    private static List<Passager> listePassagers = new ArrayList<>();
    private static int compteurNum = 1;

    static {
        // Données temporaires alignées sur la BDD (num auto-incrémenté)
        listePassagers.add(new Passager(compteurNum++, "Benali", "Karim", "Cité Tobbal, Béjaïa", "0550123456"));
        listePassagers.add(new Passager(compteurNum++, "Mansouri", "Sarah", "Hydra, Alger", "0661987654"));
        listePassagers.add(new Passager(compteurNum++, "Haddad", "Yacine", "Hai Essalam, Oran", "0770456123"));
    }

    public List<Passager> getTousLesPassagers() {
        return listePassagers;
    }

    public void ajouterPassager(String nom, String prenom, String adresse, String telephone) {
        listePassagers.add(new Passager(compteurNum++, nom, prenom, adresse, telephone));
    }

    public void supprimerPassager(Passager passager) {
        listePassagers.remove(passager);
    }

    public List<Passager> rechercherPassagers(String requete) {
        if (requete == null || requete.trim().isEmpty()) {
            return listePassagers;
        }
        String r = requete.trim().toLowerCase();
        return listePassagers.stream()
                .filter(p -> String.valueOf(p.getNum()).contains(r)
                        || (p.getNom() != null && p.getNom().toLowerCase().contains(r))
                        || (p.getPrenom() != null && p.getPrenom().toLowerCase().contains(r))
                        || (p.getAdresse() != null && p.getAdresse().toLowerCase().contains(r))
                        || (p.getTelephone() != null && p.getTelephone().toLowerCase().contains(r)))
                .collect(Collectors.toList());
    }
}