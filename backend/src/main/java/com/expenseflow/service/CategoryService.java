package com.expenseflow.service;

import com.expenseflow.repository.InMemoryStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final InMemoryStore store;

    public CategoryService(InMemoryStore store) {
        this.store = store;
    }

    public List<String> getAll()          { return store.getAllCategories(); }
    public String add(String name)        { return store.addCategory(name); }
    public boolean delete(String name)    { return store.deleteCategory(name); }
}
