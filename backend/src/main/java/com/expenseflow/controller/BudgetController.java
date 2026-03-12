package com.expenseflow.controller;

import com.expenseflow.model.Budget;
import com.expenseflow.service.BudgetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService service;

    public BudgetController(BudgetService service) {
        this.service = service;
    }

    /** GET /api/budgets */
    @GetMapping
    public List<Budget> getAll() { return service.getAll(); }

    /** POST /api/budgets — create or update (upsert by category) */
    @PostMapping
    public Budget save(@RequestBody Budget budget) { return service.save(budget); }

    /** DELETE /api/budgets/{category} */
    @DeleteMapping("/{category}")
    public ResponseEntity<Void> delete(@PathVariable String category) {
        return service.delete(category)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
