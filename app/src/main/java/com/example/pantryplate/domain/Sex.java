package com.example.pantryplate.domain;

/**
 * Biological sex used in the Mifflin-St Jeor BMR equation.
 */
public enum Sex {
    MALE,
    FEMALE;

    public static Sex fromString(String value) {
        if (value == null) {
            return MALE;
        }
        try {
            return Sex.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return MALE;
        }
    }
}
