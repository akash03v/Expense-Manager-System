package com.expenseflow.ui;

import com.expenseflow.service.ApiService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class CategoriesView extends ViewBase {

    private final ApiService api;
    private HBox formRow;
    private TextField tfName;

    public CategoriesView(ApiService api) { this.api = api; }

    @Override
    public void refresh() {
        contentRoot.getChildren().clear();
        new Thread(() -> {
            try {
                List<String> cats = api.getCategories();
                Platform.runLater(() -> build(cats));
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Server error: " + ex.getMessage(), false));
            }
        }).start();
    }

    private void build(List<String> cats) {
        Label title = pageTitle("Categories");
        Label sub   = subtitle("Organise your spending");
        VBox titleBox = new VBox(4, title, sub);

        Button addBtn = new Button("＋  Add Category");
        addBtn.setStyle(Theme.btnPrimary());
        addBtn.setOnAction(e -> toggleForm());

        HBox header = new HBox();
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(titleBox, addBtn);

        // Inline add form
        formRow = buildFormRow();
        formRow.setVisible(false);
        formRow.setManaged(false);

        // Cards grid
        FlowPane grid = new FlowPane(14, 14);
        grid.setPrefWrapLength(800);
        for (String cat : cats) {
            grid.getChildren().add(catCard(cat));
        }

        contentRoot.getChildren().addAll(header, formRow, grid);
    }

    private VBox catCard(String cat) {
        String col = Theme.catColor(cat);

        Label icon = new Label(Theme.catIcon(cat));
        icon.setStyle("-fx-font-size:22;-fx-background-color:" + col + "22;"
                    + "-fx-background-radius:12;-fx-padding:9 11;");

        Label name = new Label(cat);
        name.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:13;");

        Label badge = new Label(col);
        badge.setStyle("-fx-background-color:" + col + ";-fx-text-fill:white;"
                     + "-fx-background-radius:20;-fx-padding:2 10;-fx-font-size:11;");

        VBox card = new VBox(10, icon, name, badge);
        card.setPrefWidth(165);
        card.setStyle(Theme.cardStyle());

        // Hover highlight
        card.setOnMouseEntered(e -> card.setStyle(Theme.cardStyle()
                + "-fx-border-color:" + col + "88;"));
        card.setOnMouseExited(e  -> card.setStyle(Theme.cardStyle()));
        return card;
    }

    private HBox buildFormRow() {
        Label nameLbl = new Label("NAME:");
        nameLbl.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:11;-fx-font-weight:700;");

        tfName = new TextField();
        tfName.setPromptText("Category name");
        tfName.setStyle(Theme.inputStyle());
        tfName.setPrefWidth(200);
        tfName.setOnAction(e -> save());

        Button saveBtn = new Button("Save");
        Button cancel  = new Button("Cancel");
        saveBtn.setStyle(Theme.btnPrimary());
        cancel.setStyle(Theme.btnSecondary());
        saveBtn.setOnAction(e -> save());
        cancel.setOnAction(e -> { formRow.setVisible(false); formRow.setManaged(false); });

        HBox row = new HBox(12, nameLbl, tfName, saveBtn, cancel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color:rgba(108,99,255,0.07);"
                   + "-fx-border-color:rgba(108,99,255,0.28);"
                   + "-fx-border-radius:11;-fx-background-radius:11;"
                   + "-fx-border-width:1;-fx-padding:14 18;");
        return row;
    }

    private void toggleForm() {
        boolean show = !formRow.isVisible();
        formRow.setVisible(show);
        formRow.setManaged(show);
        if (show) tfName.requestFocus();
    }

    private void save() {
        String name = tfName.getText().trim();
        if (name.isEmpty()) { toast("Enter a name", false); return; }
        new Thread(() -> {
            try {
                api.addCategory(name);
                Platform.runLater(() -> { tfName.clear(); formRow.setVisible(false); formRow.setManaged(false); refresh(); toast("Category added!", true); });
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Error: " + ex.getMessage(), false));
            }
        }).start();
    }
}
