package com.cyberescape.util;

import java.text.Normalizer;
import java.util.Locale;

public final class TextNormalizer {

    private TextNormalizer() {}

    /** Minuscules, sans accents, espaces multiples réduits. */
    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String n = Normalizer.normalize(input, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }

    /** Comme normalize, en supprimant en plus la ponctuation. */
    public static String normalizeLettersOnly(String input) {
        return normalize(input).replaceAll("[^a-z0-9 ]", "").replaceAll("\\s+", " ").trim();
    }
}
