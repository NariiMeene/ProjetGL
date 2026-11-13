package Logique;

import Modeles.Voyage;
import java.util.ArrayList;
import java.util.List;

public class VoyageLogique {

    // Données temporaires en mémoire (en attendant la base de données)
    private static List<Voyage> listeVoyages = new ArrayList<>();

    static {
        listeVoyages.add(new Voyage("VOY-01", "Béjaïa", "Alger", "15/11/2026", "08:00", 800.0, 45));
        listeVoyages.add(new Voyage("VOY-02", "Béjaïa", "Oran", "15/11/2026", "21:00", 2200.0, 30));
        listeVoyages.add(new Voyage("VOY-03", "Alger", "Constantine", "16/11/2026", "09:30", 1500.0, 12));
        listeVoyages.add(new Voyage("VOY-04", "Béjaïa", "Sétif", "16/11/2026", "10:00", 500.0, 50));
    }

    // Écran 5 : Voir tous les voyages (Agent + Gérant)
    public List<Voyage> getTousLesVoyages() {
        return listeVoyages;
    }

    // Écran 5 : Filtrer par ville de départ et d'arrivée (Agent + Gérant)
    public List<Voyage> rechercherVoyages(String depart, String arrivee) {
        List<Voyage> resultats = new ArrayList<>();
        String dep = depart.trim().toLowerCase();
        String arr = arrivee.trim().toLowerCase();

        for (Voyage v : listeVoyages) {
            boolean matchDepart = dep.isEmpty() || v.getVilleDepart().toLowerCase().contains(dep);
            boolean matchArrivee = arr.isEmpty() || v.getVilleArrivee().toLowerCase().contains(arr);

            if (matchDepart && matchArrivee) {
                resultats.add(v);
            }
        }
        return resultats;
    }

    // Écran 6 : Ajouter un voyage (Gérant / ADMIN uniquement)
    public boolean ajouterVoyage(Voyage nouveau) {
        if (estGerant()) {
            listeVoyages.add(nouveau);
            return true;
        }
        return false;
    }

    // Écran 6 : Supprimer un voyage (Gérant / ADMIN uniquement)
    public boolean supprimerVoyage(Voyage voyage) {
        if (estGerant()) {
            return listeVoyages.remove(voyage);
        }
        return false;
    }

    private boolean estGerant() {
        return AuthentificationLogique.utilisateurConnecte != null
                && "ADMIN".equals(AuthentificationLogique.utilisateurConnecte.getRole());
    }
}