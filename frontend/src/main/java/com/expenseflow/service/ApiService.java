package com.expenseflow.service;

import com.expenseflow.model.Budget;
import com.expenseflow.model.Expense;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Central REST client — all HTTP calls to the Spring Boot backend live here.
 * JavaFX views call this service; changes propagate everywhere automatically
 * because the server is the single source of truth.
 */
public class ApiService {

    private static final String BASE = "http://localhost:8080/api";
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    // ─────────────── EXPENSES ───────────────

    public List<Expense> getExpenses() throws Exception {
        String json = get(BASE + "/expenses");
        return MAPPER.readValue(json, new TypeReference<>() {});
    }

    public Expense createExpense(Expense e) throws Exception {
        String body = MAPPER.writeValueAsString(e);
        String resp = post(BASE + "/expenses", body);
        return MAPPER.readValue(resp, Expense.class);
    }

    public Expense updateExpense(Long id, Expense e) throws Exception {
        String body = MAPPER.writeValueAsString(e);
        String resp = put(BASE + "/expenses/" + id, body);
        return MAPPER.readValue(resp, Expense.class);
    }

    public void deleteExpense(Long id) throws Exception {
        delete(BASE + "/expenses/" + id);
    }

    // ─────────────── BUDGETS ───────────────

    public List<Budget> getBudgets() throws Exception {
        String json = get(BASE + "/budgets");
        return MAPPER.readValue(json, new TypeReference<>() {});
    }

    public Budget saveBudget(Budget b) throws Exception {
        String body = MAPPER.writeValueAsString(b);
        String resp = post(BASE + "/budgets", body);
        return MAPPER.readValue(resp, Budget.class);
    }

    public void deleteBudget(String category) throws Exception {
        delete(BASE + "/budgets/" + URLEncoder.encode(category, StandardCharsets.UTF_8));
    }

    // ─────────────── CATEGORIES ───────────────

    public List<String> getCategories() throws Exception {
        String json = get(BASE + "/categories");
        return MAPPER.readValue(json, new TypeReference<>() {});
    }

    public String addCategory(String name) throws Exception {
        String body = MAPPER.writeValueAsString(java.util.Map.of("name", name));
        return post(BASE + "/categories", body);
    }

    public void deleteCategory(String name) throws Exception {
        delete(BASE + "/categories/" + URLEncoder.encode(name, StandardCharsets.UTF_8));
    }

    // ─────────────── HTTP helpers ───────────────

    private String get(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .header("Accept", "application/json")
                .build();
        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 400) throw new RuntimeException("GET " + url + " → " + res.statusCode());
        return res.body();
    }

    private String post(String url, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 400) throw new RuntimeException("POST " + url + " → " + res.statusCode());
        return res.body();
    }

    private String put(String url, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 400) throw new RuntimeException("PUT " + url + " → " + res.statusCode());
        return res.body();
    }

    private void delete(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .DELETE()
                .build();
        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 400) throw new RuntimeException("DELETE " + url + " → " + res.statusCode());
    }
}
