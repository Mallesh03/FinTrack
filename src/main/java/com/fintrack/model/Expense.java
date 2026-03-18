package com.fintrack.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Represents an Expense transaction.
 * OOP Concept: INHERITANCE — extends Transaction (the base class).
 * Has its own unique field: `priority`
 */
@Entity
@DiscriminatorValue("EXPENSE")
public class Expense extends Transaction {

    @Enumerated(EnumType.STRING)
    private Priority priority = Priority.MEDIUM;

    public enum Priority {
        LOW, MEDIUM, HIGH
    }

    public Expense() {}

    public Expense(String description, Double amount, Category category, LocalDate date, String note, Priority priority) {
        super(description, amount, category, date, note);
        this.priority = priority;
    }

    // ──────────── OOP: Polymorphism ────────────
    @Override
    public TransactionType getType() {
        return TransactionType.EXPENSE;
    }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
}
