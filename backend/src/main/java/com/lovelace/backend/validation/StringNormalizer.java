package com.lovelace.backend.validation;

public class  StringNormalizer {

    public static String normalize (String input) {
        return input== null ? null : input.strip();
    }
}
