# 💸 ExpenseFlow — JavaFX + Spring Boot

A full reimplementation of the ExpenseFlow React app using:
- **Spring Boot 3** REST API (in-memory, no database)
- **JavaFX 21** desktop UI
- **Jackson** for JSON (de)serialisation
- **Java 21** / **Maven 3.8+**

---

## Project Structure

```
expenseflow/
├── pom.xml                  ← parent (build both modules)
├── backend/                 ← Spring Boot REST API
│   └── src/main/java/com/expenseflow/
│       ├── ExpenseFlowApplication.java
│       ├── model/           Expense.java, Budget.java
│       ├── repository/      InMemoryStore.java   ← single source of truth
│       ├── service/         ExpenseService, BudgetService, CategoryService
│       └── controller/      ExpenseController, BudgetController,
│                            CategoryController, CorsConfig
└── frontend/                ← JavaFX desktop app
    └── src/main/java/com/expenseflow/
        ├── model/           Expense.java, Budget.java
        ├── service/         ApiService.java  ← all HTTP calls
        └── ui/
            ├── MainApp.java          ← entry point, sidebar, navigation
            ├── Theme.java            ← colours, styles (mirrors React T object)
            ├── ViewBase.java         ← base class: toast, helpers
            ├── DashboardView.java
            ├── ExpensesView.java
            ├── BudgetsView.java
            ├── CategoriesView.java
            └── ReportsView.java
```

---

## REST API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET    | `/api/expenses`          | List all expenses |
| POST   | `/api/expenses`          | Create expense |
| PUT    | `/api/expenses/{id}`     | Update expense |
| DELETE | `/api/expenses/{id}`     | Delete expense |
| GET    | `/api/budgets`           | List budgets |
| POST   | `/api/budgets`           | Create/update budget |
| DELETE | `/api/budgets/{category}`| Delete budget |
| GET    | `/api/categories`        | List categories |
| POST   | `/api/categories`        | Add category `{"name":"X"}` |
| DELETE | `/api/categories/{name}` | Delete category |

All state lives in **InMemoryStore** on the server.  
The JavaFX client calls the REST API on every action, so every view
always reflects the latest server state — no stale local copies.

---

## How to Run

### Prerequisites
- Java 21+
- Maven 3.8+

### 1 — Start the Spring Boot backend

```bash
cd backend
mvn spring-boot:run
# Server starts on http://localhost:8080
```

### 2 — Start the JavaFX frontend (new terminal)

```bash
cd frontend
mvn javafx:run
```

The desktop window will open and connect to `localhost:8080`.

---

## Build fat JARs

```bash
# Backend
cd backend && mvn package
java -jar target/expenseflow-backend-1.0.0.jar

# Frontend
cd frontend && mvn package
java -jar target/expenseflow-frontend-1.0.0.jar
```

---

## How real-time sync works

```
JavaFX View  →  ApiService.java  →  HTTP  →  Spring REST  →  InMemoryStore
                                  ←  JSON  ←             ←
```

Every add/edit/delete in the UI:
1. Calls `ApiService` (Java `HttpClient`)
2. Which POSTs/PUTs/DELETEs to the Spring Boot REST API
3. `InMemoryStore` is updated (single source of truth)
4. The view calls `refresh()` which re-fetches from the API

This means **any client** (another JavaFX window, curl, Postman) will see
the same data because everything goes through the REST layer.
