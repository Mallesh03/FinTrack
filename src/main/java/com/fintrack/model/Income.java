package com.fintrack.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Represents an Income transaction.
 * OOP Concept: INHERITANCE — extends Transaction (the base class).
 * Has its own unique field: `source`
 */
@Entity
@DiscriminatorValue("INCOME")
public class Income extends Transaction {

    private String source; // e.g., "Company Name", "Client Name"

    public Income() {}

    public Income(String description, Double amount, Category category, LocalDate date, String note, String source) {
        super(description, amount, category, date, note);
        this.source = source;
    }

    // ──────────── OOP: Polymorphism ────────────
    @Override
    public TransactionType getType() {
        return TransactionType.INCOME;
    }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
