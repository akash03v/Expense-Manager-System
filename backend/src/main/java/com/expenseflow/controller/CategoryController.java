package com.expenseflow.controller;

import com.expenseflow.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    /** GET /api/categories */
    @GetMapping
    public List<String> getAll() { return service.getAll(); }

    /** POST /api/categories   body: { "name": "Travel" } */
    @PostMapping
    public String add(@RequestBody Map<String, String> body) {
        return service.add(body.get("name"));
    }

    /** DELETE /api/categories/{name} */
    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name) {
        return service.delete(name)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
