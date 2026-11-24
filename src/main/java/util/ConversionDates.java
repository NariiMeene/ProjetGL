package util;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

// Conversions entre les types java.time (utilisés dans les modèles) et java.sql (utilisés par JDBC).
// Toutes les méthodes acceptent null et le renvoient tel quel.
public class ConversionDates {

    public static Date versSql(LocalDate date) {
        return date != null ? Date.valueOf(date) : null;
    }

    public static Time versSql(LocalTime heure) {
        return heure != null ? Time.valueOf(heure) : null;
    }

    public static LocalDate versLocalDate(Date date) {
        return date != null ? date.toLocalDate() : null;
    }

    public static LocalTime versLocalTime(Time heure) {
        return heure != null ? heure.toLocalTime() : null;
    }
}