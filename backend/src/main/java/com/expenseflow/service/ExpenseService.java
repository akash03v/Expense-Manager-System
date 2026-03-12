package com.expenseflow.service;

import com.expenseflow.model.Expense;
import com.expenseflow.repository.InMemoryStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExpenseService {

    private final InMemoryStore store;

    public ExpenseService(InMemoryStore store) {
        this.store = store;
    }

    public List<Expense> getAll() { return store.getAllExpenses(); }

    public Optional<Expense> getById(Long id) { return store.getExpenseById(id); }

    public Expense create(Expense e) { return store.createExpense(e); }

    public Optional<Expense> update(Long id, Expense e) { return store.updateExpense(id, e); }

    public boolean delete(Long id) { return store.deleteExpense(id); }
}
