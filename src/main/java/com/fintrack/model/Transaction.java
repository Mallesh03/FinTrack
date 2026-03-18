package com.fintrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * Base Entity class for all financial transactions.
 * OOP Concepts Demonstrated:
 *   - ENCAPSULATION: All fields are private, accessed via getters/setters
 *   - ABSTRACTION: Common transaction fields are defined here, shared by subclasses
 *   - INHERITANCE: Income and Expense extend this class
 */
@Entity
@Table(name = "transactions")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "transaction_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Description is required")
    @Column(nullable = false)
    private String description;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Column(nullable = false)
    private Double amount;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @NotNull(message = "Date is required")
    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String note;

    // ──────────── OOP: Encapsulation via Constructors ────────────
    protected Transaction() {}

    protected Transaction(String description, Double amount, Category category, LocalDate date, String note) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    // ──────────── Getters & Setters (Encapsulation) ────────────
    public Long getId() { return id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    // ──────────── OOP: Abstract Method (Polymorphism) ────────────
    /**
     * Returns the type of transaction.
     * Each subclass MUST implement this differently.
     */
    public abstract TransactionType getType();
}
