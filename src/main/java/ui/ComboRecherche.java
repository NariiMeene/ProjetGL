package ui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Liste déroulante avec recherche intégrée.
 *
 * - On peut ouvrir la liste avec la flèche et choisir à la souris (comme un ComboBox normal).
 * - OU taper directement dans le champ : la liste se filtre en direct et s'ouvre toute seule.
 *
 * La recherche se fait COLONNE PAR COLONNE : ce qui est tapé est comparé au début
 * de chaque champ séparément (nom, prénom, téléphone, code...), jamais à un gros texte
 * qui mélange tout. Majuscules et accents sont ignorés. Plusieurs mots sont acceptés
 * (ex : "ahmed 0555") : chaque mot doit correspondre au début d'un champ.
 *
 * Utilisation :
 *   ComboRecherche<Bus> combo = new ComboRecherche<>(Bus::toString);
 *   combo.setElements(listeDeBus);
 *   Bus choisi = combo.getValue();   // null si rien n'est choisi
 */
public class ComboRecherche<T> extends ComboBox<T> {

    private final ObservableList<T> source = FXCollections.observableArrayList();
    private final FilteredList<T> filtre = new FilteredList<>(source, t -> true);
    private final Function<T, String> affichage;
    private final Function<T, List<String>> champs;
    private boolean enMiseAJour = false;

    /** Un seul champ de recherche : le texte affiché. */
    public ComboRecherche(Function<T, String> affichage) {
        this(affichage, t -> List.of(affichage.apply(t)));
    }

    /**
     * @param affichage texte montré dans la liste et dans le champ une fois l'élément choisi
     * @param champs    les colonnes sur lesquelles on cherche (une chaîne par colonne)
     */
    public ComboRecherche(Function<T, String> affichage, Function<T, List<String>> champs) {
        this.affichage = affichage;
        this.champs = champs;

        setEditable(true);
        super.setItems(filtre);

        setConverter(new StringConverter<>() {
            @Override
            public String toString(T t) {
                return t == null ? "" : affichage.apply(t);
            }

            @Override
            public T fromString(String s) {
                if (s == null || s.trim().isEmpty()) return null;
                // 1) texte exactement identique à un élément
                for (T t : source) {
                    if (affichage.apply(t).equals(s)) return t;
                }
                // 2) la recherche ne laisse qu'un seul résultat : on le prend
                if (filtre.size() == 1) return filtre.get(0);
                return null;
            }
        });

        // Quand l'utilisateur tape : filtrer la liste
        getEditor().textProperty().addListener((obs, ancien, nouveau) -> {
            if (enMiseAJour) return;
            T selection = getValue();
            // Le texte vient d'un choix dans la liste : on ne filtre pas
            if (selection != null && affichage.apply(selection).equals(nouveau)) return;
            String saisie = nouveau == null ? "" : nouveau;
            // runLater : laisse le ComboBox finir sa propre mise à jour avant de filtrer
            Platform.runLater(() -> appliquerFiltre(saisie));
        });

        // Un élément vient d'être choisi : on remet la liste complète
        valueProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau != null) {
                Platform.runLater(() -> {
                    T garde = getValue();
                    enMiseAJour = true;
                    try {
                        filtre.setPredicate(t -> true);
                    } finally {
                        enMiseAJour = false;
                    }
                    // sécurité : le ComboBox ne doit pas perdre le choix quand la liste change
                    if (garde != null && getValue() == null) setValue(garde);
                });
            }
        });

        // Si on quitte le champ avec un texte qui ne correspond à rien : on vide
        getEditor().focusedProperty().addListener((obs, avait, a) -> {
            if (!a && getValue() == null) {
                enMiseAJour = true;
                try {
                    getEditor().clear();
                    filtre.setPredicate(t -> true);
                } finally {
                    enMiseAJour = false;
                }
            }
        });
    }

    /** Remplace tous les éléments de la liste. */
    public void setElements(Collection<? extends T> elements) {
        source.setAll(elements);
    }

    /** Vide le choix et le texte, et remet la liste complète. */
    public void reinitialiser() {
        enMiseAJour = true;
        try {
            setValue(null);
            getEditor().clear();
            filtre.setPredicate(t -> true);
        } finally {
            enMiseAJour = false;
        }
    }

    private void appliquerFiltre(String saisie) {
        TextField editeur = getEditor();

        // Entre-temps, un élément a été choisi dans la liste : ne rien casser
        T selection = getValue();
        if (selection != null && affichage.apply(selection).equals(editeur.getText())) return;

        enMiseAJour = true;
        try {
            filtre.setPredicate(t -> correspond(saisie, champs.apply(t)));

            // Le ComboBox peut effacer le texte quand la liste change : on le remet
            if (!saisie.equals(editeur.getText())) {
                editeur.setText(saisie);
                editeur.positionCaret(saisie.length());
            }
        } finally {
            enMiseAJour = false;
        }

        if (editeur.isFocused()) {
            if (filtre.isEmpty()) {
                hide();
            } else if (!isShowing()) {
                show();
            }
        }
    }

    /** minuscules + sans accents + sans espaces autour. */
    public static String normaliser(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    /**
     * Vrai si chaque mot tapé correspond au DÉBUT d'une colonne (ou d'un mot de cette colonne).
     * Chaque colonne est comparée séparément : on ne mélange jamais les colonnes entre elles.
     */
    public static boolean correspond(String saisie, List<String> colonnes) {
        String q = normaliser(saisie);
        if (q.isEmpty()) return true;

        List<String> cols = new ArrayList<>();
        for (String c : colonnes) {
            if (c != null) cols.add(normaliser(c));
        }

        for (String mot : q.split("\\s+")) {
            boolean trouve = false;
            for (String col : cols) {
                if (debuteParMot(col, mot)) {
                    trouve = true;
                    break;
                }
            }
            if (!trouve) return false;
        }
        return true;
    }

    // Le mot est au début de la colonne, ou au début d'un des mots de la colonne (ex : "ali" dans "ben ali")
    private static boolean debuteParMot(String colonne, String mot) {
        if (colonne.startsWith(mot)) return true;
        for (String partie : colonne.split("[\\s,;|#/()-]+")) {
            if (partie.startsWith(mot)) return true;
        }
        return false;
    }
}