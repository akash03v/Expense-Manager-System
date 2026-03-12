package com.expenseflow.ui;

import com.expenseflow.model.Budget;
import com.expenseflow.model.Expense;
import com.expenseflow.service.ApiService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class BudgetsView extends ViewBase {

    private final ApiService api;
    private VBox formBox;
    private ComboBox<String> cbCategory;
    private TextField tfLimit;

    public BudgetsView(ApiService api) { this.api = api; }

    @Override
    public void refresh() {
        contentRoot.getChildren().clear();
        new Thread(() -> {
            try {
                List<Expense> expenses  = api.getExpenses();
                List<Budget>  budgets   = api.getBudgets();
                List<String>  cats      = api.getCategories();
                Platform.runLater(() -> build(expenses, budgets, cats));
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Server error: " + ex.getMessage(), false));
            }
        }).start();
    }

    private void build(List<Expense> expenses, List<Budget> budgets, List<String> cats) {
        // Header
        Label title = pageTitle("Budgets");
        Label sub   = subtitle("Set limits and track progress");
        VBox titleBox = new VBox(4, title, sub);

        Button addBtn = new Button("＋  New Budget");
        addBtn.setStyle(Theme.btnPrimary());
        addBtn.setOnAction(e -> toggleForm());

        HBox header = new HBox();
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(titleBox, addBtn);

        // Form
        formBox = buildForm(cats);
        formBox.setVisible(false);
        formBox.setManaged(false);

        // Grid of budget cards
        FlowPane grid = new FlowPane(16, 16);
        grid.setPrefWrapLength(700);

        if (budgets.isEmpty()) {
            Label empty = new Label("🐷\n\nNo budgets yet");
            empty.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:18;-fx-text-alignment:center;");
            empty.setAlignment(Pos.CENTER);
            grid.getChildren().add(empty);
        } else {
            for (Budget b : budgets) {
                double spent = expenses.stream()
                        .filter(e -> b.getCategory().equals(e.getCategory()))
                        .mapToDouble(Expense::getAmount).sum();
                double pct = b.getLimit() > 0 ? Math.min(spent / b.getLimit() * 100, 100) : 0;
                grid.getChildren().add(budgetCard(b, spent, pct));
            }
        }

        contentRoot.getChildren().addAll(header, formBox, grid);
    }

    private VBox budgetCard(Budget b, double spent, double pct) {
        String col = Theme.catColor(b.getCategory());
        String pc  = pct >= 100 ? Theme.DANGER : pct >= 80 ? Theme.WARN : Theme.SUCCESS;

        Label icon = new Label(Theme.catIcon(b.getCategory()));
        icon.setStyle("-fx-font-size:22;-fx-background-color:" + col + "22;"
                    + "-fx-background-radius:12;-fx-padding:9 11;");

        Label catLbl = new Label(b.getCategory());
        catLbl.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:14;");
        Label monthly = new Label("Monthly");
        monthly.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:11;");
        VBox catBox = new VBox(2, catLbl, monthly);
        HBox.setHgrow(catBox, Priority.ALWAYS);

        Label pctLbl = new Label((int) pct + "%");
        pctLbl.setStyle("-fx-text-fill:" + pc + ";-fx-font-weight:800;-fx-font-size:24;");

        HBox top = new HBox(12, icon, catBox, pctLbl);
        top.setAlignment(Pos.CENTER_LEFT);

        StackPane bar = progressBar(pct, col);

        Label spentLbl = new Label("Spent: " + Theme.fmt(spent));
        spentLbl.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-size:12;");
        Label limitLbl = new Label("Limit: " + Theme.fmt(b.getLimit()));
        limitLbl.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-size:12;");
        HBox bottomRow = new HBox();
        HBox.setHgrow(spentLbl, Priority.ALWAYS);
        bottomRow.getChildren().addAll(spentLbl, limitLbl);

        Button del = new Button("🗑  Remove");
        del.setStyle(Theme.btnDanger() + "-fx-max-width:infinity;");
        del.setMaxWidth(Double.MAX_VALUE);
        del.setOnAction(e -> deleteBudget(b.getCategory()));

        VBox card = new VBox(14, top, bar, bottomRow);

        if (pct >= 80) {
            Label warn = new Label(pct >= 100 ? "⚠  Budget exceeded!" : "⚠  Budget almost reached!");
            warn.setStyle("-fx-text-fill:" + (pct >= 100 ? Theme.DANGER : Theme.WARN) + ";"
                        + "-fx-background-color:" + (pct >= 100 ? "rgba(255,71,87,0.08)" : "rgba(247,183,49,0.08)") + ";"
                        + "-fx-border-color:" + (pct >= 100 ? "rgba(255,71,87,0.22)" : "rgba(247,183,49,0.22)") + ";"
                        + "-fx-border-radius:8;-fx-background-radius:8;-fx-border-width:1;"
                        + "-fx-padding:8 12;-fx-font-size:12;");
            card.getChildren().add(warn);
        }

        card.getChildren().add(del);
        card.setStyle(Theme.cardStyle());
        card.setPrefWidth(320);
        return card;
    }

    private VBox buildForm(List<String> cats) {
        Label title = new Label("🐷  New Budget");
        title.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:15;");

        cbCategory = new ComboBox<>();
        cbCategory.getItems().addAll(cats);
        if (!cats.isEmpty()) cbCategory.setValue(cats.get(0));
        cbCategory.setStyle(Theme.inputStyle());
        cbCategory.setMaxWidth(Double.MAX_VALUE);

        tfLimit = new TextField();
        tfLimit.setPromptText("e.g. 5000");
        tfLimit.setStyle(Theme.inputStyle());

        GridPane grid = new GridPane();
        grid.setHgap(14); grid.setVgap(12);
        grid.add(fg("CATEGORY", cbCategory), 0, 0);
        grid.add(fg("LIMIT (₹)", tfLimit),   1, 0);
        ColumnConstraints cc = new ColumnConstraints();
        cc.setPercentWidth(50);
        grid.getColumnConstraints().addAll(cc, cc);

        Button saveBtn   = new Button("✅  Save");
        Button cancelBtn = new Button("Cancel");
        saveBtn.setStyle(Theme.btnPrimary());
        cancelBtn.setStyle(Theme.btnSecondary());
        saveBtn.setOnAction(e -> saveBudget());
        cancelBtn.setOnAction(e -> { formBox.setVisible(false); formBox.setManaged(false); });

        HBox btnRow = new HBox(12, saveBtn, cancelBtn);

        VBox form = new VBox(16, title, grid, btnRow);
        form.setStyle("-fx-background-color:rgba(108,99,255,0.07);"
                    + "-fx-border-color:rgba(108,99,255,0.28);"
                    + "-fx-border-radius:13;-fx-background-radius:13;"
                    + "-fx-border-width:1;-fx-padding:22;");
        return form;
    }

    private void toggleForm() {
        boolean show = !formBox.isVisible();
        formBox.setVisible(show);
        formBox.setManaged(show);
    }

    private void saveBudget() {
        if (tfLimit.getText().isBlank()) { toast("Enter a limit", false); return; }
        double lim;
        try { lim = Double.parseDouble(tfLimit.getText()); }
        catch (NumberFormatException e) { toast("Invalid limit", false); return; }

        Budget b = new Budget(cbCategory.getValue(), lim);
        new Thread(() -> {
            try {
                api.saveBudget(b);
                Platform.runLater(() -> { tfLimit.clear(); formBox.setVisible(false); formBox.setManaged(false); refresh(); toast("Budget saved!", true); });
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Error: " + ex.getMessage(), false));
            }
        }).start();
    }

    private void deleteBudget(String cat) {
        new Thread(() -> {
            try {
                api.deleteBudget(cat);
                Platform.runLater(() -> { refresh(); toast("Budget removed.", true); });
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Error: " + ex.getMessage(), false));
            }
        }).start();
    }

    private VBox fg(String label, javafx.scene.Node field) {
        return new VBox(6, fieldLabel(label), field);
    }
}
