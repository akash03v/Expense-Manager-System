package com.expenseflow.service;

import com.expenseflow.model.Budget;
import com.expenseflow.repository.InMemoryStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BudgetService {

    private final InMemoryStore store;

    public BudgetService(InMemoryStore store) {
        this.store = store;
    }

    public List<Budget> getAll()          { return store.getAllBudgets(); }
    public Budget save(Budget b)          { return store.saveBudget(b); }
    public boolean delete(String cat)     { return store.deleteBudget(cat); }
}
