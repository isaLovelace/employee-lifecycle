package com.lovelace.backend.shared.util;

import java.text.Normalizer;
import java.util.Locale;

public final class StringNormalizer {

    private StringNormalizer() {
    }

    public static String normalizeInput(final String input) {
        return input == null ? null : input.strip();
    }

    public static String normalizeForEmail(final String component) {
        return Normalizer
                .normalize(component.toLowerCase(Locale.ROOT),
                        Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z]", "");
    }
}
