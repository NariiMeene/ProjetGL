package Logique;

import Modeles.Bus;
import java.util.ArrayList;
import java.util.List;

public class BusLogique {

    private static List<Bus> listeBus = new ArrayList<>();

    static {
        listeBus.add(new Bus("BUS-01", "01245-116-06", "Mercedes Tourismo", 50, "En service"));
        listeBus.add(new Bus("BUS-02", "04589-118-06", "Yutong ZK6122", 45, "En service"));
        listeBus.add(new Bus("BUS-03", "09812-115-16", "Higer KLQ6129", 35, "Maintenance"));
    }

    public List<Bus> getTousLesBus() {
        return listeBus;
    }

    public boolean ajouterBus(Bus nouveau) {
        if (estGerant()) {
            listeBus.add(nouveau);
            return true;
        }
        return false;
    }

    public boolean supprimerBus(Bus bus) {
        if (estGerant()) {
            return listeBus.remove(bus);
        }
        return false;
    }

    public void basculerEtat(Bus bus) {
        if (estGerant() && bus != null) {
            bus.setEtat("En service".equals(bus.getEtat()) ? "Maintenance" : "En service");
        }
    }

    private boolean estGerant() {
        return AuthentificationLogique.utilisateurConnecte != null
                && "ADMIN".equals(AuthentificationLogique.utilisateurConnecte.getRole());
    }
}