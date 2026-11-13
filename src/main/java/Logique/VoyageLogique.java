package Logique;

import Modeles.Destination;
import Modeles.Voyage;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VoyageLogique {

    private static List<Voyage> listeVoyages = new ArrayList<>();
    private static int compteurCode = 1;

    static {
        Voyage v1 = new Voyage(compteurCode++, LocalDate.of(2026, 11, 15), LocalTime.of(8, 0), 4, 800.0, 18, "01234-126-06");
        Voyage v2 = new Voyage(compteurCode++, LocalDate.of(2026, 11, 15), LocalTime.of(10, 30), 8, 2200.0, 30, "04589-125-16");
        Voyage v3 = new Voyage(compteurCode++, LocalDate.of(2026, 11, 16), LocalTime.of(14, 0), 5, 1500.0, 12, "08712-124-31");
        // Même bus que v1 ("01234-126-06"), mais le lendemain : valide !
        Voyage v4 = new Voyage(compteurCode++, LocalDate.of(2026, 11, 16), LocalTime.of(16, 45), 3, 500.0, 25, "01234-126-06");

        List<Destination> dests = new DestinationLogique().getToutesLesDestinations();
        if (dests != null && !dests.isEmpty()) {
            v1.ajouterDestination(dests.get(0));
            if (dests.size() > 1) {
                v1.ajouterDestination(dests.get(1));
                v2.ajouterDestination(dests.get(1));
            }
            if (dests.size() > 2) {
                v3.ajouterDestination(dests.get(2));
            }
            v4.ajouterDestination(dests.get(0));
        }

        listeVoyages.add(v1);
        listeVoyages.add(v2);
        listeVoyages.add(v3);
        listeVoyages.add(v4);
    }

    public List<Voyage> getTousLesVoyages() {
        return listeVoyages;
    }

    public Voyage rechercherParCode(int codeVoyage) {
        return listeVoyages.stream()
                .filter(v -> v.getCodevoyage() == codeVoyage)
                .findFirst()
                .orElse(null);
    }

    // Vérifie si le bus est disponible sur le créneau [dateDepart + heureDepart, + duree]
    public boolean estBusDisponible(String matricule, LocalDate dateDepart, LocalTime heureDepart, int duree) {
        if (matricule == null || dateDepart == null || heureDepart == null || duree <= 0) {
            return false;
        }
        LocalDateTime debutNouv = LocalDateTime.of(dateDepart, heureDepart);
        LocalDateTime finNouv = debutNouv.plusHours(duree);

        for (Voyage v : listeVoyages) {
            if (v.getMatricule() != null && v.getMatricule().equalsIgnoreCase(matricule.trim()) && v.getDateDepart() != null) {
                LocalTime heureEx = v.getHeureDepart() != null ? v.getHeureDepart() : LocalTime.of(8, 0);
                LocalDateTime debutEx = LocalDateTime.of(v.getDateDepart(), heureEx);
                LocalDateTime finEx = debutEx.plusHours(v.getDuree());

                boolean chevauchement = debutNouv.isBefore(finEx) && finNouv.isAfter(debutEx);
                if (debutNouv.equals(debutEx) || chevauchement) {
                    return false; // Le bus est déjà en voyage sur ce créneau
                }
            }
        }
        return true;
    }

    public List<Voyage> rechercherVoyages(String requete) {
        if (requete == null || requete.trim().isEmpty()) {
            return listeVoyages;
        }
        String r = requete.trim().toLowerCase();

        return listeVoyages.stream()
                .filter(v -> String.valueOf(v.getCodevoyage()).contains(r)
                        || (v.getCodeDest() != null && v.getCodeDest().toLowerCase().contains(r))
                        || (v.getDateDepart() != null && v.getDateDepart().toString().contains(r))
                        || (v.getHeureDepart() != null && v.getHeureDepart().toString().contains(r))
                        || (v.getMatricule() != null && v.getMatricule().toLowerCase().contains(r)))
                .collect(Collectors.toList());
    }

    public boolean ajouterVoyage(LocalDate dateDepart, LocalTime heureDepart, int duree, double prix, String matricule, List<Destination> destinations) {
        if (!estGerant() || dateDepart == null || heureDepart == null || duree <= 0 || prix < 0
                || matricule == null || matricule.trim().isEmpty()) {
            return false;
        }
        // Un bus peut faire plusieurs voyages, mais pas sur deux créneaux qui se chevauchent
        if (!estBusDisponible(matricule, dateDepart, heureDepart, duree)) {
            return false;
        }

        Voyage nouveauVoyage = new Voyage(compteurCode++, dateDepart, heureDepart, duree, prix, 0, matricule.trim());
        if (destinations != null) {
            for (Destination d : destinations) {
                nouveauVoyage.ajouterDestination(d);
            }
        }
        listeVoyages.add(nouveauVoyage);
        return true;
    }

    public boolean ajouterVoyage(LocalDate dateDepart, int duree, double prix, String matricule, List<Destination> destinations) {
        return ajouterVoyage(dateDepart, LocalTime.of(8, 0), duree, prix, matricule, destinations);
    }

    public boolean affecterDestination(int codeVoyage, Destination destination) {
        if (!estGerant() || destination == null) return false;
        Voyage v = rechercherParCode(codeVoyage);
        if (v == null) return false;
        boolean dejaPresente = v.getDestinations().stream()
                .anyMatch(d -> d.getCode() == destination.getCode());
        if (dejaPresente) return false;
        v.ajouterDestination(destination);
        return true;
    }

    public boolean retirerDestination(int codeVoyage, int codeDestination) {
        if (!estGerant()) return false;
        Voyage v = rechercherParCode(codeVoyage);
        if (v == null) return false;
        return v.getDestinations().removeIf(d -> d.getCode() == codeDestination);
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