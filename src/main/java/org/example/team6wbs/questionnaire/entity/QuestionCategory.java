package org.example.team6wbs.questionnaire.entity;

public enum QuestionCategory {
    ABO("ABO"),
    RH("Rh"),
    ANTIBODY_ID("Antibody ID"),
    AUTOANTIBODY_ID("Autoantibody ID"),
    CROSSMATCH("Crossmatch");

    private final String displayName;

    QuestionCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static QuestionCategory fromString(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        for (QuestionCategory category : QuestionCategory.values()) {
            if (category.name().equalsIgnoreCase(value) ||
                    category.displayName.equalsIgnoreCase(value)) {
                return category;
            }
        }
        return null;
    }
}