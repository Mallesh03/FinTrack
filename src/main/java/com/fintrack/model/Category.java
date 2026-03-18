package com.fintrack.model;

/**
 * Enum representing expense/income categories.
 * OOP Concept: Enum usage for type safety and OOP encapsulation.
 */
public enum Category {
    FOOD("🍕 Food"),
    TRANSPORT("🚗 Transport"),
    HEALTH("💊 Health"),
    ENTERTAINMENT("🎬 Entertainment"),
    SHOPPING("🛍️ Shopping"),
    SALARY("💼 Salary"),
    FREELANCE("💻 Freelance"),
    INVESTMENT("📈 Investment"),
    UTILITIES("💡 Utilities"),
    OTHER("📦 Other");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
