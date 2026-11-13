package Logique;

import Modeles.Bus;
import java.util.ArrayList;
import java.util.List;

public class BusLogique {

    private static List<Bus> listeBus = new ArrayList<>();

    static {
        listeBus.add(new Bus("01234-126-06", "Mercedes-Benz", "Travego", 50, "En service"));
        listeBus.add(new Bus("04589-125-16", "Hyundai", "Universe", 45, "En service"));
        listeBus.add(new Bus("08712-124-31", "Yutong", "ZK6122H9", 53, "Maintenance"));
    }

    public List<Bus> getTousLesBus() {
        return listeBus;
    }

    public boolean ajouterBus(Bus nouveau) {
        if (nouveau.getMatricule().isEmpty() || nouveau.getNbplaces() <= 0) {
            return false;
        }
        for (Bus b : listeBus) {
            if (b.getMatricule().equalsIgnoreCase(nouveau.getMatricule())) {
                return false;
            }
        }
        listeBus.add(nouveau);
        return true;
    }

    public void basculerEtat(Bus bus) {
        if ("En service".equals(bus.getEtat())) {
            bus.setEtat("Maintenance");
        } else {
            bus.setEtat("En service");
        }
    }

    public void supprimerBus(Bus bus) {
        listeBus.remove(bus);
    }
}