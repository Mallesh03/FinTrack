package com.fintrack.controller;

import com.fintrack.model.*;
import com.fintrack.service.TransactionService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * Web Controller — handles HTTP requests and prepares data for Thymeleaf views.
 * OOP Concept: Separation of Concerns via MVC pattern.
 */
@Controller
public class TransactionController {

    private final TransactionService service;
    private double monthlyBudget = 0.0; // Default budget

    @Autowired
    public TransactionController(TransactionService service) {
        this.service = service;
    }

    // Start with a clean slate
    @PostConstruct
    public void init() {
        // No demo data seeded here anymore
        // service.seedDemoData();
    }

    // ──── Dashboard (Main Page) ────

    @GetMapping("/")
    public String dashboard(Model model) {
        // Stats
        model.addAttribute("totalIncome", service.getTotalIncome());
        model.addAttribute("totalExpense", service.getTotalExpense());
        model.addAttribute("netBalance", service.getNetBalance());

        // All Transactions for the table
        model.addAttribute("transactions", service.getAllTransactions());

        // Budget Alert
        double budgetUsage = service.getBudgetUsagePercent(monthlyBudget);
        model.addAttribute("budgetUsage", String.format("%.0f", budgetUsage));
        model.addAttribute("budgetAlert", budgetUsage >= 80);
        model.addAttribute("monthlyBudget", monthlyBudget);

        // Monthly Summary
        model.addAttribute("monthlySummary", service.getMonthlySummary());

        // Chart Data (as JSON strings for Chart.js)
        Map<String, Double> categoryData = service.getExpenseByCategory();
        model.addAttribute("chartLabels", categoryData.keySet().stream().toList());
        model.addAttribute("chartData", categoryData.values().stream().toList());

        // Form dropdowns
        model.addAttribute("categories", Category.values());
        model.addAttribute("priorities", Expense.Priority.values());

        return "dashboard";
    }

    // ──── Add Income ────

    @PostMapping("/add-income")
    public String addIncome(
            @RequestParam String description,
            @RequestParam Double amount,
            @RequestParam Category category,
            @RequestParam(defaultValue = "") String note,
            @RequestParam(defaultValue = "") String source) {
        service.saveIncome(description, amount, category, LocalDate.now(), note, source);
        return "redirect:/";
    }

    // ──── Add Expense ────

    @PostMapping("/add-expense")
    public String addExpense(
            @RequestParam String description,
            @RequestParam Double amount,
            @RequestParam Category category,
            @RequestParam(defaultValue = "") String note,
            @RequestParam(defaultValue = "MEDIUM") Expense.Priority priority) {
        service.saveExpense(description, amount, category, LocalDate.now(), note, priority);
        return "redirect:/";
    }

    // ──── Delete Transaction ────

    @PostMapping("/delete/{id}")
    public String deleteTransaction(@PathVariable Long id) {
        service.deleteTransaction(id);
        return "redirect:/";
    }

    // ──── Update Budget ────

    @PostMapping("/set-budget")
    public String setBudget(@RequestParam Double budget) {
        this.monthlyBudget = budget;
        return "redirect:/";
    }

    // ──── Reset Dashboard Data ────

    @PostMapping("/reset")
    public String resetData() {
        service.deleteAllTransactions();
        this.monthlyBudget = 0.0; // Resetting to 0
        return "redirect:/";
    }
}
