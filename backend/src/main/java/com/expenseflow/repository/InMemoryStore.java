package com.expenseflow.repository;

import com.expenseflow.model.Budget;
import com.expenseflow.model.Expense;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory store — no database needed.
 * All state lives here while the backend is running.
 */
@Repository
public class InMemoryStore {

    private final AtomicLong expenseIdSeq = new AtomicLong(9);

    // Use LinkedHashMap to preserve insertion order
    private final Map<Long, Expense> expenses = new LinkedHashMap<>();
    private final Map<String, Budget> budgets  = new LinkedHashMap<>();
    private final List<String> categories = new ArrayList<>();

    public InMemoryStore() {
        // Seed expenses
        addExpense(new Expense(1L, "Lunch at Saravana Bhavan", "Food & Dining",  450,  "2026-03-09", "Team lunch",   false));
        addExpense(new Expense(2L, "Uber to Office",           "Transportation",  180,  "2026-03-09", "",             true));
        addExpense(new Expense(3L, "Netflix Subscription",     "Entertainment",   649,  "2026-03-08", "Monthly plan", true));
        addExpense(new Expense(4L, "Electricity Bill",         "Utilities",      1200,  "2026-03-07", "March bill",   false));
        addExpense(new Expense(5L, "Grocery Shopping",         "Food & Dining",  2340,  "2026-03-06", "Big Basket",   false));
        addExpense(new Expense(6L, "Gym Membership",           "Healthcare",      999,  "2026-03-05", "Monthly",      true));
        addExpense(new Expense(7L, "Online Course",            "Education",      1499,  "2026-03-04", "Java course",  false));
        addExpense(new Expense(8L, "Amazon Shopping",          "Shopping",       3200,  "2026-03-03", "Electronics",  false));

        // Seed budgets
        budgets.put("Food & Dining",   new Budget("Food & Dining",   8000));
        budgets.put("Transportation",  new Budget("Transportation",  3000));
        budgets.put("Entertainment",   new Budget("Entertainment",   2000));
        budgets.put("Utilities",       new Budget("Utilities",       4000));
        budgets.put("Healthcare",      new Budget("Healthcare",      3000));
        budgets.put("Shopping",        new Budget("Shopping",        5000));

        // Seed categories
        categories.addAll(List.of(
            "Food & Dining","Transportation","Housing","Entertainment",
            "Shopping","Healthcare","Education","Utilities","Travel","Other"
        ));
    }

    // ---- Expenses ----
    private void addExpense(Expense e) { expenses.put(e.getId(), e); }

    public List<Expense> getAllExpenses() {
        List<Expense> list = new ArrayList<>(expenses.values());
        list.sort(Comparator.comparing(Expense::getDate).reversed());
        return list;
    }

    public Optional<Expense> getExpenseById(Long id) {
        return Optional.ofNullable(expenses.get(id));
    }

    public Expense createExpense(Expense e) {
        e.setId(expenseIdSeq.getAndIncrement());
        expenses.put(e.getId(), e);
        return e;
    }

    public Optional<Expense> updateExpense(Long id, Expense updated) {
        if (!expenses.containsKey(id)) return Optional.empty();
        updated.setId(id);
        expenses.put(id, updated);
        return Optional.of(updated);
    }

    public boolean deleteExpense(Long id) {
        return expenses.remove(id) != null;
    }

    // ---- Budgets ----
    public List<Budget> getAllBudgets() { return new ArrayList<>(budgets.values()); }

    public Budget saveBudget(Budget b) {
        budgets.put(b.getCategory(), b);
        return b;
    }

    public boolean deleteBudget(String category) {
        return budgets.remove(category) != null;
    }

    // ---- Categories ----
    public List<String> getAllCategories() { return new ArrayList<>(categories); }

    public String addCategory(String name) {
        if (!categories.contains(name)) categories.add(name);
        return name;
    }

    public boolean deleteCategory(String name) { return categories.remove(name); }
}
