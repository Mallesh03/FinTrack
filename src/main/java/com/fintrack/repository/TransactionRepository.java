package com.fintrack.repository;

import com.fintrack.model.Transaction;
import com.fintrack.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Transaction data access.
 * Spring Data JPA auto-implements all CRUD methods.
 * OOP Concept: ABSTRACTION — we declare WHAT we want, Spring handles HOW.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Find by category
    List<Transaction> findByCategory(Category category);

    // Find all transactions in a date range
    List<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate);

    // Find this month's transactions
    @Query("SELECT t FROM Transaction t WHERE MONTH(t.date) = MONTH(CURRENT_DATE) AND YEAR(t.date) = YEAR(CURRENT_DATE)")
    List<Transaction> findCurrentMonthTransactions();

    // Sum of income
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE TYPE(t) = com.fintrack.model.Income")
    Double getTotalIncome();

    // Sum of expenses
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE TYPE(t) = com.fintrack.model.Expense")
    Double getTotalExpense();
}
