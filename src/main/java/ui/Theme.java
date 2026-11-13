package ui;

public class Theme {
    public static final String BOUTON_CARTE =
        "-fx-background-color: #162d47; -fx-text-fill: white;" +
        "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;";
    public static final String BOUTON_MARQUE =
         "-fx-background-color: rgba(10, 20, 32, 0.45);" +
         "-fx-background-radius: 16 0 0 16;";
    public static final String BOUTON_LOGO =
         "-fx-font-size: 135px; -fx-font-weight: 900; -fx-text-fill: #0d1d30;" +
         "-fx-font-family: 'Segoe UI Black', 'Arial Black', sans-serif;";
    public static final String BOUTON_REDUIRE =
         "-fx-background-color: rgba(255, 255, 255, 0.12);" +
        "-fx-background-radius: 20;" +
        "-fx-border-color: transparent;" +
        "-fx-padding: 4 12 4 12;" +
        "-fx-cursor: hand;" +
        "-fx-focus-color: transparent;" +
        "-fx-faint-focus-color: transparent;";
     public static final String BOUTON_AGRANDIR =
        "-fx-background-color: rgba(255, 255, 255, 0.12);" +
        "-fx-background-radius: 20;" +
        "-fx-background-insets: 0;" +
        "-fx-border-color: transparent;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 4 12 4 12;" +
        "-fx-cursor: hand;" +
        "-fx-focus-color: transparent;" +
        "-fx-faint-focus-color: transparent;";

    public static final String BOUTON_Close =
         "-fx-background-color: #e74c3c;" +
        "-fx-background-radius: 20;" +
        "-fx-border-color: transparent;" +
        "-fx-padding: 4 12 4 12;" +
        "-fx-cursor: hand;" +
        "-fx-focus-color: transparent;" +
        "-fx-faint-focus-color: transparent;";
   public static final String underline_field =
        "-fx-background-color: transparent;" +
        "-fx-control-inner-background: transparent;" +
        "-fx-background-insets: 0;" +
        "-fx-background-radius: 0;" +
        "-fx-border-color: transparent transparent #3482c4 transparent;" +
        "-fx-border-width: 0 0 2 0;" +
        "-fx-border-insets: 0;" +
        "-fx-border-radius: 0;" +
        "-fx-focus-color: transparent;" +
        "-fx-faint-focus-color: transparent;" +
        "-fx-text-fill: white;" +
        "-fx-prompt-text-fill: #8a9bb0;" +
        "-fx-highlight-fill: #3482c4;" +
        "-fx-padding: 8 2 8 2;";
       

        public static final String BTN_PRIMAIRE =
    "-fx-background-color: #2563eb;" +
    "-fx-text-fill: white;" +
    "-fx-font-weight: bold;" +
    "-fx-font-size: 14px;" +
    "-fx-background-radius: 6;" +
    "-fx-cursor: hand;";


public static final String TITRE =
    "-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #3482c4;";

public static final String MESSAGE_ERREUR =
    "-fx-text-fill: #f87171; -fx-font-size: 12px;";

public static final String MESSAGE_SUCCES =
    "-fx-text-fill: #4ade80; -fx-font-size: 12px;";

public static final String MARQUE_NOM =
    "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;";

public static final String MARQUE_SOUS_TITRE =
    "-fx-font-size: 13px; -fx-text-fill: #64748b;";

//ACCUEIL
public static final String CARTE =
    "-fx-background-color: linear-gradient(to bottom right, #0b1623, #162d47);" +
    "-fx-background-radius: 16;" +
    "-fx-border-color: rgba(52, 130, 196, 0.25);" +
    "-fx-border-radius: 16;" +
    "-fx-border-width: 1;";

public static final String LOGO_NAV =
    "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;";

public static final String TITRE_PAGE =
    "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;";

public static final String NAV_BTN =
    "-fx-background-color: transparent; -fx-text-fill: #9fb3c8;" +
    "-fx-font-size: 13px; -fx-padding: 8 16 8 16;" +
    "-fx-background-radius: 20; -fx-background-insets: 0;" +
    "-fx-cursor: hand;" +
    "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";

public static final String NAV_BTN_SURVOL =
    "-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white;" +
    "-fx-font-size: 13px; -fx-padding: 8 16 8 16;" +
    "-fx-background-radius: 20; -fx-background-insets: 0;" +
    "-fx-cursor: hand;" +
    "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";

public static final String NAV_BTN_ACTIF =
    "-fx-background-color: #e2e8f0; -fx-text-fill: #0f1f33;" +
    "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8 16 8 16;" +
    "-fx-background-radius: 20; -fx-background-insets: 0;" +
    "-fx-cursor: hand;" +
    "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";


public static final String BTN_DECONNEXION =
            "-fx-background-color: rgba(239, 68, 68, 0.15);" +
            "-fx-text-fill: #f87171;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 16;" +
            "-fx-padding: 6 14 6 14;" +
            "-fx-cursor: hand;";

    public static final String BTN_DECONNEXION_SURVOL =
            "-fx-background-color: rgba(239, 68, 68, 0.30);" +
            "-fx-text-fill: #fca5a5;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 16;" +
            "-fx-padding: 6 14 6 14;" +
            "-fx-cursor: hand;";


    // Ajoutez d'autres styles ici selon vos besoins

    // Bouton d'ajout / validation principal (formulaires en bas de page)
    public static final String BTN_AJOUT =
            "-fx-background-color: #2563eb;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 8 16 8 16;" +
            "-fx-cursor: hand;";

    public static final String BTN_AJOUT_SURVOL =
            "-fx-background-color: #1d4ed8;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 8 16 8 16;" +
            "-fx-cursor: hand;";

    // Bouton Supprimer / Annuler dans les tableaux (pilule rouge moderne)
    public static final String BTN_DANGER_TABLE =
            "-fx-background-color: rgba(239, 68, 68, 0.16);" +
            "-fx-text-fill: #f87171;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 5 12 5 12;" +
            "-fx-cursor: hand;";

    public static final String BTN_DANGER_TABLE_SURVOL =
            "-fx-background-color: #ef4444;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 5 12 5 12;" +
            "-fx-cursor: hand;";

    // Bouton Modifier / Changer état dans les tableaux (pilule bleue/ambre)
    public static final String BTN_ACTION_TABLE =
            "-fx-background-color: rgba(59, 130, 246, 0.16);" +
            "-fx-text-fill: #60a5fa;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 5 12 5 12;" +
            "-fx-cursor: hand;";

    public static final String BTN_ACTION_TABLE_SURVOL =
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 5 12 5 12;" +
            "-fx-cursor: hand;";

    
    // Barre de recherche rapide au-dessus des tableaux
    public static final String CHAMP_RECHERCHE =
            "-fx-background-color: rgba(255, 255, 255, 0.06);" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #94a3b8;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: rgba(255, 255, 255, 0.14);" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 7 14 7 14;" +
            "-fx-font-size: 13px;";

    public static final String CHAMP_RECHERCHE_FOCUS =
            "-fx-background-color: rgba(255, 255, 255, 0.09);" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #94a3b8;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #3b82f6;" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 7 14 7 14;" +
            "-fx-font-size: 13px;";
}


