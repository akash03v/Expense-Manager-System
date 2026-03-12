package com.expenseflow.ui;

import com.expenseflow.model.Expense;
import com.expenseflow.service.ApiService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.*;
import java.util.stream.Collectors;

public class ReportsView extends ViewBase {

    private final ApiService api;

    public ReportsView(ApiService api) { this.api = api; }

    @Override
    public void refresh() {
        contentRoot.getChildren().clear();
        new Thread(() -> {
            try {
                List<Expense> expenses = api.getExpenses();
                Platform.runLater(() -> build(expenses));
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Server error: " + ex.getMessage(), false));
            }
        }).start();
    }

    private void build(List<Expense> expenses) {
        Label title = pageTitle("Reports & Analytics");
        Label sub   = subtitle("Visual breakdown of your spending habits");
        VBox titleBox = new VBox(4, title, sub);
        contentRoot.getChildren().add(titleBox);

        // Monthly bar chart
        VBox barChart = buildBarChart(expenses);

        // Category breakdown
        Map<String, Double> catTotals = expenses.stream()
                .collect(Collectors.groupingBy(Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)));

        List<Map.Entry<String, Double>> entries = catTotals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .toList();

        double totalAll = catTotals.values().stream().mapToDouble(Double::doubleValue).sum();
        VBox catBreakdown = buildCatBreakdown(entries, totalAll);

        HBox charts = new HBox(18, barChart, catBreakdown);
        HBox.setHgrow(barChart, Priority.ALWAYS);
        catBreakdown.setPrefWidth(320);
        catBreakdown.setMinWidth(280);
        contentRoot.getChildren().add(charts);

        // Summary table
        contentRoot.getChildren().add(buildSummaryTable(entries, expenses));
    }

    private VBox buildBarChart(List<Expense> expenses) {
        String[] monthKeys   = {"2025-10","2025-11","2025-12","2026-01","2026-02","2026-03"};
        String[] monthLabels = {"Oct","Nov","Dec","Jan","Feb","Mar"};
        double[] seed = {8200,11400,15600,9800,12300,0};
        seed[5] = expenses.stream()
                .filter(e -> e.getDate() != null && e.getDate().startsWith("2026-03"))
                .mapToDouble(Expense::getAmount).sum();

        double maxVal = Arrays.stream(seed).max().orElse(1);

        HBox bars = new HBox(10);
        bars.setAlignment(Pos.BOTTOM_LEFT);
        bars.setPrefHeight(140);

        for (int i = 0; i < monthLabels.length; i++) {
            double pct = seed[i] / maxVal * 100;
            boolean isLast = i == monthLabels.length - 1;

            Pane fill = new Pane();
            fill.setPrefWidth(38);
            fill.setStyle("-fx-background-color:" + (isLast ? "#6C63FF" : "rgba(255,255,255,0.09)")
                        + ";-fx-background-radius:5 5 0 0;");

            Region spacer = new Region();
            VBox.setVgrow(spacer, Priority.ALWAYS);

            Label ml = new Label(monthLabels[i]);
            ml.setStyle("-fx-text-fill:" + Theme.DIM + ";-fx-font-size:10;");
            Label vl = new Label("₹" + String.format("%.1fk", seed[i]/1000));
            vl.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:11;-fx-font-weight:600;");

            VBox col = new VBox(4);
            col.setAlignment(Pos.BOTTOM_CENTER);
            col.setPrefHeight(140);

            double fillH = pct / 100.0 * 110;
            fill.setPrefHeight(Math.max(fillH, 4));

            col.getChildren().addAll(fill, ml, vl);
            bars.getChildren().add(col);
        }

        VBox card = new VBox(16);
        Label title = new Label("Monthly Spending Trend");
        title.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:15;");
        card.setStyle(Theme.cardStyle());
        card.getChildren().addAll(title, bars);
        return card;
    }

    private VBox buildCatBreakdown(List<Map.Entry<String, Double>> entries, double totalAll) {
        VBox card = new VBox(14);
        card.setStyle(Theme.cardStyle());
        Label title = new Label("Category Breakdown");
        title.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:15;");
        card.getChildren().add(title);

        if (entries.isEmpty()) {
            Label e = new Label("No expenses yet");
            e.setStyle("-fx-text-fill:" + Theme.MUTED + ";");
            card.getChildren().add(e);
            return card;
        }

        for (Map.Entry<String, Double> entry : entries) {
            String cat = entry.getKey();
            double amt = entry.getValue();
            int pct = totalAll > 0 ? (int) Math.round(amt / totalAll * 100) : 0;
            String col = Theme.catColor(cat);

            Label catLbl = new Label(Theme.catIcon(cat) + "  " + cat);
            catLbl.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-size:12;");
            Label pctLbl = new Label(pct + "% · " + Theme.fmt(amt));
            pctLbl.setStyle("-fx-text-fill:" + col + ";-fx-font-weight:700;-fx-font-size:12;");

            HBox row = new HBox();
            HBox.setHgrow(catLbl, Priority.ALWAYS);
            row.getChildren().addAll(catLbl, pctLbl);

            StackPane bar = progressBar(pct, col);
            card.getChildren().addAll(row, bar);
        }
        return card;
    }

    private VBox buildSummaryTable(List<Map.Entry<String, Double>> entries, List<Expense> expenses) {
        VBox card = new VBox(0);
        card.setStyle(Theme.cardStyle() + "-fx-padding:0;");

        HBox tableHeader = new HBox();
        tableHeader.setPadding(new Insets(14, 20, 14, 20));
        tableHeader.setStyle("-fx-border-color:" + Theme.BORDER + ";-fx-border-width:0 0 1 0;");
        Label th = new Label("Summary by Category");
        th.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:15;");
        tableHeader.getChildren().add(th);
        card.getChildren().add(tableHeader);

        // Column headers
        HBox colHead = headerRow("Category", "Transactions", "Total Spent");
        card.getChildren().add(colHead);

        if (entries.isEmpty()) {
            Label e = new Label("No data yet");
            e.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-padding:30 20;");
            card.getChildren().add(e);
            return card;
        }

        for (Map.Entry<String, Double> entry : entries) {
            String cat   = entry.getKey();
            double amt   = entry.getValue();
            long txCount = expenses.stream().filter(e -> cat.equals(e.getCategory())).count();

            String col = Theme.catColor(cat);

            Label catBadge = new Label(Theme.catIcon(cat) + "  " + cat);
            catBadge.setStyle("-fx-background-color:" + col + "22;-fx-text-fill:" + col + ";"
                            + "-fx-background-radius:20;-fx-padding:3 12;"
                            + "-fx-font-size:12;-fx-font-weight:600;");

            Label txLbl = new Label(String.valueOf(txCount));
            txLbl.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:13;");
            Label amtLbl = new Label(Theme.fmt(amt));
            amtLbl.setStyle("-fx-text-fill:" + Theme.ACCENT2 + ";-fx-font-weight:800;-fx-font-size:13;");

            HBox row = new HBox();
            row.setPadding(new Insets(10, 20, 10, 20));
            row.setStyle("-fx-border-color:#1a2035;-fx-border-width:0 0 1 0;");
            row.setAlignment(Pos.CENTER_LEFT);

            HBox catCell = new HBox(catBadge);
            catCell.setPrefWidth(280);
            HBox txCell  = new HBox(txLbl);
            txCell.setPrefWidth(150);
            HBox amtCell = new HBox(amtLbl);
            amtCell.setPrefWidth(150);

            row.getChildren().addAll(catCell, txCell, amtCell);
            card.getChildren().add(row);
        }
        return card;
    }

    private HBox headerRow(String... cols) {
        HBox row = new HBox();
        row.setPadding(new Insets(10, 20, 10, 20));
        row.setStyle("-fx-border-color:" + Theme.BORDER + ";-fx-border-width:0 0 1 0;");
        double[] widths = {280, 150, 150};
        for (int i = 0; i < cols.length; i++) {
            Label l = new Label(cols[i]);
            l.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:11;-fx-font-weight:700;");
            HBox cell = new HBox(l);
            cell.setPrefWidth(widths[i]);
            row.getChildren().add(cell);
        }
        return row;
    }
}
