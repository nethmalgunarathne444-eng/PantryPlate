package com.example.pantryplate.domain;

/**
 * Activity level multipliers for estimating daily maintenance calories from BMR.
 */
public enum ActivityLevel {
    SEDENTARY("Sedentary (little or no exercise)", 1.2),
    LIGHTLY_ACTIVE("Lightly active (1–3 days/week)", 1.375),
    MODERATELY_ACTIVE("Moderately active (3–5 days/week)", 1.55),
    VERY_ACTIVE("Very active (6–7 days/week)", 1.725),
    EXTRA_ACTIVE("Extra active (physical job / 2x training)", 1.9);

    private final String label;
    private final double factor;

    ActivityLevel(String label, double factor) {
        this.label = label;
        this.factor = factor;
    }

    public String getLabel() {
        return label;
    }

    public double getFactor() {
        return factor;
    }

    public static ActivityLevel fromString(String value) {
        if (value == null) {
            return MODERATELY_ACTIVE;
        }
        try {
            return ActivityLevel.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            for (ActivityLevel level : values()) {
                if (level.label.equalsIgnoreCase(value.trim())) {
                    return level;
                }
            }
            return MODERATELY_ACTIVE;
        }
    }
}
