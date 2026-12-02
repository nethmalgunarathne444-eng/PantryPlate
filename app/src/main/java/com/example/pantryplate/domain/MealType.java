package com.example.pantryplate.domain;

/**
 * Meal categories for the food log.
 */
public enum MealType {
    BREAKFAST("Breakfast", 0),
    LUNCH("Lunch", 1),
    DINNER("Dinner", 2),
    SNACK("Snack", 3);

    private final String label;
    private final int sortOrder;

    MealType(String label, int sortOrder) {
        this.label = label;
        this.sortOrder = sortOrder;
    }

    public String getLabel() {
        return label;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public static MealType fromString(String value) {
        if (value == null) {
            return SNACK;
        }
        try {
            return MealType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return SNACK;
        }
    }
}
