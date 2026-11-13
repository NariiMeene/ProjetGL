package Logique;

import Modeles.Voyage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VoyageLogique {

    private static List<Voyage> listeVoyages = new ArrayList<>();
    private static int compteurCode = 1;

    static {
        listeVoyages.add(new Voyage(compteurCode++, LocalDate.of(2026, 11, 15), 4, 800.0, 18, "01234-126-06"));
        listeVoyages.add(new Voyage(compteurCode++, LocalDate.of(2026, 11, 15), 8, 2200.0, 30, "04589-125-16"));
        listeVoyages.add(new Voyage(compteurCode++, LocalDate.of(2026, 11, 16), 5, 1500.0, 12, "08712-124-31"));
        listeVoyages.add(new Voyage(compteurCode++, LocalDate.of(2026, 11, 16), 3, 500.0, 25, "01234-126-06"));
    }

    public List<Voyage> getTousLesVoyages() {
        return listeVoyages;
    }

    public List<Voyage> rechercherVoyages(String requete) {
        if (requete == null || requete.trim().isEmpty()) {
            return listeVoyages;
        }
        String r = requete.trim().toLowerCase();

        return listeVoyages.stream()
                .filter(v -> String.valueOf(v.getCodevoyage()).contains(r)
                        || (v.getDateDepart() != null && v.getDateDepart().toString().contains(r))
                        || (v.getMatricule() != null && v.getMatricule().toLowerCase().contains(r)))
                .collect(Collectors.toList());
    }

    public boolean ajouterVoyage(LocalDate dateDepart, int duree, double prix, String matricule) {
        if (!estGerant() || dateDepart == null || duree <= 0 || prix < 0 || matricule == null || matricule.trim().isEmpty()) {
            return false;
        }
        listeVoyages.add(new Voyage(compteurCode++, dateDepart, duree, prix, 0, matricule.trim()));
        return true;
    }

    public boolean supprimerVoyage(Voyage voyage) {
        if (estGerant()) {
            return listeVoyages.remove(voyage);
        }
        return false;
    }

    private boolean estGerant() {
        if (AuthentificationLogique.utilisateurConnecte == null) {
            return false;
        }
        String role = AuthentificationLogique.utilisateurConnecte.getRole();
        return "ADMIN".equalsIgnoreCase(role) || "gerant".equalsIgnoreCase(role);
    }
}