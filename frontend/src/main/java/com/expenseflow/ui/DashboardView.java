package com.expenseflow.ui;

import com.expenseflow.model.Budget;
import com.expenseflow.model.Expense;
import com.expenseflow.service.ApiService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.List;

public class DashboardView extends ViewBase {

    private final ApiService api;
    private final Runnable goExpenses;

    public DashboardView(ApiService api, Runnable goExpenses) {
        this.api = api;
        this.goExpenses = goExpenses;
    }

    @Override
    public void refresh() {
        contentRoot.getChildren().clear();
        new Thread(() -> {
            try {
                List<Expense> expenses = api.getExpenses();
                List<Budget>  budgets  = api.getBudgets();
                List<String>  cats     = api.getCategories();
                Platform.runLater(() -> build(expenses, budgets, cats));
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Could not reach server: " + ex.getMessage(), false));
            }
        }).start();
    }

    private void build(List<Expense> expenses, List<Budget> budgets, List<String> cats) {
        double monthTotal = expenses.stream()
                .filter(e -> e.getDate() != null && e.getDate().startsWith("2026-03"))
                .mapToDouble(Expense::getAmount).sum();

        // ── Header row ──
        Label title = pageTitle("Dashboard");
        Label sub   = subtitle("Here's your financial overview");
        VBox titleBox = new VBox(4, title, sub);

        Button addBtn = new Button("＋  Add Expense");
        addBtn.setStyle(Theme.btnPrimary());
        addBtn.setOnAction(e -> goExpenses.run());

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        header.getChildren().addAll(titleBox, addBtn);

        // ── Stat cards ──
        HBox stats = new HBox(14,
            statCard("📉", Theme.fmt(monthTotal),   "This Month",   Theme.ACCENT),
            statCard("🐷", String.valueOf(budgets.size()), "Budgets", Theme.SUCCESS),
            statCard("🧾", String.valueOf(expenses.size()), "Transactions", Theme.ACCENT2),
            statCard("🏷", String.valueOf(cats.size()), "Categories", Theme.WARN)
        );
        for (javafx.scene.Node n : stats.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
            ((Region)n).setMaxWidth(Double.MAX_VALUE);
        }

        // ── Recent expenses + budget progress ──
        VBox recentCard  = buildRecentExpenses(expenses);
        VBox budgetCard  = buildBudgetProgress(expenses, budgets);

        HBox bottom = new HBox(18, recentCard, budgetCard);
        HBox.setHgrow(recentCard, Priority.ALWAYS);
        budgetCard.setPrefWidth(320);
        budgetCard.setMinWidth(280);

        contentRoot.getChildren().addAll(header, stats, bottom);
    }

    private VBox buildRecentExpenses(List<Expense> expenses) {
        VBox card = new VBox(0);
        card.setStyle(Theme.cardStyle());

        Label title = new Label("Recent Expenses");
        title.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:15;-fx-padding:0 0 14 0;");
        card.getChildren().add(title);

        if (expenses.isEmpty()) {
            Label empty = new Label("No expenses yet");
            empty.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-padding:30 0;");
            card.getChildren().add(empty);
            return card;
        }

        int limit = Math.min(6, expenses.size());
        for (int i = 0; i < limit; i++) {
            Expense e = expenses.get(i);
            card.getChildren().add(expenseRow(e));
        }
        return card;
    }

    private HBox expenseRow(Expense e) {
        String col = Theme.catColor(e.getCategory());

        Label icon = new Label(Theme.catIcon(e.getCategory()));
        icon.setStyle("-fx-font-size:16;-fx-background-color:" + col + "22;"
                    + "-fx-background-radius:9;-fx-padding:7 9;");

        Label name = new Label(e.getTitle());
        name.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:600;-fx-font-size:13;");
        Label date = new Label(e.getDate() + (e.isRecurring() ? "  🔄" : ""));
        date.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:11;");
        VBox info = new VBox(2, name, date);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label amt = new Label(Theme.fmt(e.getAmount()));
        amt.setStyle("-fx-text-fill:" + Theme.ACCENT2 + ";-fx-font-weight:800;-fx-font-size:13;");

        HBox row = new HBox(12, icon, info, amt);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(9, 0, 9, 0));
        row.setStyle("-fx-border-color:" + Theme.BORDER + ";-fx-border-width:0 0 1 0;");
        return row;
    }

    private VBox buildBudgetProgress(List<Expense> expenses, List<Budget> budgets) {
        VBox card = new VBox(14);
        card.setStyle(Theme.cardStyle());

        Label title = new Label("Budget Progress");
        title.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:15;");
        card.getChildren().add(title);

        if (budgets.isEmpty()) {
            Label empty = new Label("No budgets yet");
            empty.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-padding:20 0;");
            card.getChildren().add(empty);
            return card;
        }

        int limit = Math.min(5, budgets.size());
        for (int i = 0; i < limit; i++) {
            Budget b = budgets.get(i);
            double spent = expenses.stream()
                    .filter(e -> b.getCategory().equals(e.getCategory()))
                    .mapToDouble(Expense::getAmount).sum();
            double pct = b.getLimit() > 0 ? Math.min(spent / b.getLimit() * 100, 100) : 0;
            String pc = pct >= 100 ? Theme.DANGER : pct >= 80 ? Theme.WARN : Theme.SUCCESS;

            Label catLbl = new Label(Theme.catIcon(b.getCategory()) + "  " + b.getCategory());
            catLbl.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-size:13;-fx-font-weight:600;");
            Label pctLbl = new Label((int) pct + "%");
            pctLbl.setStyle("-fx-text-fill:" + pc + ";-fx-font-weight:700;");

            HBox row = new HBox();
            HBox.setHgrow(catLbl, Priority.ALWAYS);
            row.getChildren().addAll(catLbl, pctLbl);

            StackPane bar = progressBar(pct, Theme.catColor(b.getCategory()));
            card.getChildren().addAll(row, bar);
        }
        return card;
    }
}
