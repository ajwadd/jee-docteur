package com.clinicmanager.util;

import java.time.LocalTime;

/**
 * Utilitaire pour parser les heures de manière robuste,
 * en gérant les différents séparateurs selon la locale du navigateur
 * (ex: "14:20" en anglais vs "14,20" en français).
 */
public class TimeParseUtil {

    /**
     * Parse une chaîne horaire en LocalTime, en normalisant les virgules en deux-points.
     * Accepte "14:20", "14,20", "9:00", "09,30", etc.
     *
     * @param timeStr la chaîne à parser
     * @return le LocalTime correspondant
     * @throws java.time.format.DateTimeParseException si le format est invalide
     */
    public static LocalTime parse(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) {
            throw new IllegalArgumentException("L'heure ne peut pas être vide.");
        }
        // Normaliser : remplacer les virgules par des deux-points
        String normalized = timeStr.trim().replace(',', ':');
        return LocalTime.parse(normalized);
    }
}
