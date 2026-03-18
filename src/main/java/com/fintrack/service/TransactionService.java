package com.fintrack.service;

import com.fintrack.model.*;
import com.fintrack.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Business Logic Layer for all financial operations.
 * OOP Concept: ABSTRACTION — hides complex logic from the Controller.
 * Uses Java Streams for filtering and aggregating data.
 */
@Service
public class TransactionService {

    private final TransactionRepository repository;

    @Autowired
    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    // ──── CRUD Operations ────

    public void saveIncome(String description, Double amount, Category category,
                           LocalDate date, String note, String source) {
        Income income = new Income(description, amount, category, date, note, source);
        repository.save(income);
    }

    public void saveExpense(String description, Double amount, Category category,
                            LocalDate date, String note, Expense.Priority priority) {
        Expense expense = new Expense(description, amount, category, date, note, priority);
        repository.save(expense);
    }

    public void deleteTransaction(Long id) {
        repository.deleteById(id);
    }

    public void deleteAllTransactions() {
        repository.deleteAll();
    }

    public List<Transaction> getAllTransactions() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .collect(Collectors.toList());
    }

    // ──── Dashboard Analytics ────

    public double getTotalIncome() {
        return Optional.ofNullable(repository.getTotalIncome()).orElse(0.0);
    }

    public double getTotalExpense() {
        return Optional.ofNullable(repository.getTotalExpense()).orElse(0.0);
    }

    public double getNetBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    // ──── Budget Alert Logic ────

    /**
     * Returns the percentage of budget used.
     * If over 80%, the UI will show a red warning banner.
     */
    public double getBudgetUsagePercent(double monthlyBudget) {
        if (monthlyBudget <= 0) return 0;
        List<Transaction> monthlyTx = repository.findCurrentMonthTransactions();
        double monthlyExpense = monthlyTx.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
        return (monthlyExpense / monthlyBudget) * 100.0;
    }

    public double getMonthlyExpenseTotal() {
        List<Transaction> monthlyTx = repository.findCurrentMonthTransactions();
        return monthlyTx.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    // ──── Chart Data - Category Breakdown ────

    /**
     * Returns a map of category display name -> total amount spent.
     * Used for the Pie Chart in Chart.js.
     */
    public Map<String, Double> getExpenseByCategory() {
        return repository.findAll().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().getDisplayName(),
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    // ──── Monthly Summary ────

    /**
     * Generates a human-readable monthly summary string.
     */
    public String getMonthlySummary() {
        double monthlyExpense = getMonthlyExpenseTotal();
        double totalExpense = getTotalExpense();

        if (totalExpense == 0) return "No expenses recorded yet. Start tracking your spending!";

        Map<String, Double> byCategory = getExpenseByCategory();
        Optional<Map.Entry<String, Double>> topCategory = byCategory.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        String month = Month.of(LocalDate.now().getMonthValue()).name();
        String topCatName = topCategory.map(Map.Entry::getKey).orElse("N/A");
        double topCatPercent = topCategory.map(e -> (e.getValue() / totalExpense) * 100).orElse(0.0);

        return String.format("In %s, you spent ₹%.0f. 🏆 Top Category: %s (%.0f%% of total spending).",
                month, monthlyExpense, topCatName, topCatPercent);
    }

    // ──── Seed Data (Demo Transactions) ────

    public void seedDemoData() {
        if (repository.count() > 0) return; // Don't duplicate if already seeded

        saveIncome("Monthly Salary", 50000.0, Category.SALARY,
                LocalDate.now().minusDays(15), "Main income", "TechCorp Pvt Ltd");
        saveIncome("Freelance Project", 12000.0, Category.FREELANCE,
                LocalDate.now().minusDays(10), "Web design project", "Client: ABC Startup");

        saveExpense("Grocery Shopping", 3500.0, Category.FOOD,
                LocalDate.now().minusDays(8), "Weekly groceries", Expense.Priority.HIGH);
        saveExpense("Uber Rides", 1200.0, Category.TRANSPORT,
                LocalDate.now().minusDays(5), "Office commute", Expense.Priority.MEDIUM);
        saveExpense("Netflix + Spotify", 800.0, Category.ENTERTAINMENT,
                LocalDate.now().minusDays(3), "Monthly subscriptions", Expense.Priority.LOW);
        saveExpense("Doctor Visit", 1500.0, Category.HEALTH,
                LocalDate.now().minusDays(2), "Routine checkup", Expense.Priority.HIGH);
        saveExpense("New Shoes", 2500.0, Category.SHOPPING,
                LocalDate.now().minusDays(1), "Sports shoes", Expense.Priority.LOW);
        saveExpense("Electricity Bill", 900.0, Category.UTILITIES,
                LocalDate.now(), "Monthly utility", Expense.Priority.HIGH);
    }
}
