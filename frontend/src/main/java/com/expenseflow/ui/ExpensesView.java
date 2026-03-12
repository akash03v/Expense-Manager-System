package com.expenseflow.ui;

import com.expenseflow.model.Expense;
import com.expenseflow.service.ApiService;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.List;

public class ExpensesView extends ViewBase {

    private final ApiService api;
    private ObservableList<Expense> data = FXCollections.observableArrayList();
    private List<String> categories = List.of();

    // Form fields
    private TextField tfTitle, tfAmount, tfDate, tfNotes;
    private ComboBox<String> cbCategory;
    private CheckBox chkRecurring;
    private VBox formBox;
    private Label formTitle;
    private Expense editing = null;
    private Label statsLabel;

    public ExpensesView(ApiService api) {
        this.api = api;
    }

    @Override
    public void refresh() {
        contentRoot.getChildren().clear();
        data.clear();
        new Thread(() -> {
            try {
                List<Expense> expenses = api.getExpenses();
                List<String>  cats     = api.getCategories();
                Platform.runLater(() -> {
                    this.categories = cats;
                    data.setAll(expenses);
                    build();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Server error: " + ex.getMessage(), false));
            }
        }).start();
    }

    private void build() {
        // ── Header ──
        Label title = pageTitle("Expenses");
        statsLabel = subtitle(data.size() + " transactions · Total " + totalStr());
        VBox titleBox = new VBox(4, title, statsLabel);

        Button addBtn = new Button("＋  Add Expense");
        addBtn.setStyle(Theme.btnPrimary());
        addBtn.setOnAction(e -> openForm(null));

        HBox header = new HBox();
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(titleBox, addBtn);

        // ── Inline form (hidden by default) ──
        formBox = buildForm();
        formBox.setVisible(false);
        formBox.setManaged(false);

        // ── Table ──
        TableView<Expense> table = buildTable();

        contentRoot.getChildren().addAll(header, formBox, table);
    }

    @SuppressWarnings("unchecked")
    private TableView<Expense> buildTable() {
        TableView<Expense> table = new TableView<>(data);
        table.setStyle("-fx-background-color:" + Theme.CARD + ";"
                     + "-fx-border-color:" + Theme.BORDER + ";"
                     + "-fx-border-radius:12;"
                     + "-fx-background-radius:12;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(48);
        table.prefHeightProperty().bind(table.fixedCellSizeProperty().multiply(
                javafx.beans.binding.Bindings.size(table.getItems()).add(1.1)));

        TableColumn<Expense, String> colTitle = col("Title", 250);
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        styleTextCol(colTitle, Theme.TEXT, true);

        TableColumn<Expense, String> colCat = new TableColumn<>("Category");
        colCat.setCellValueFactory(d -> new SimpleStringProperty(
                Theme.catIcon(d.getValue().getCategory()) + "  " + d.getValue().getCategory()));
        colCat.setPrefWidth(180);
        colCat.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                String rawCat = getTableView().getItems().get(getIndex()).getCategory();
                String col    = Theme.catColor(rawCat);
                Label lbl = new Label(s);
                lbl.setStyle("-fx-background-color:" + col + "22;-fx-text-fill:" + col + ";"
                           + "-fx-background-radius:20;-fx-padding:3 12;-fx-font-size:12;-fx-font-weight:600;");
                setGraphic(lbl);
                setText(null);
            }
        });

        TableColumn<Expense, String> colDate = col("Date", 100);
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        styleTextCol(colDate, Theme.MUTED, false);

        TableColumn<Expense, String> colAmt = new TableColumn<>("Amount");
        colAmt.setCellValueFactory(d -> new SimpleStringProperty(Theme.fmt(d.getValue().getAmount())));
        colAmt.setPrefWidth(110);
        styleTextCol(colAmt, Theme.ACCENT2, true);

        TableColumn<Expense, String> colRecur = new TableColumn<>("Recurring");
        colRecur.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isRecurring() ? "🔄 Yes" : "—"));
        colRecur.setPrefWidth(90);
        styleTextCol(colRecur, Theme.MUTED, false);

        TableColumn<Expense, Void> colActions = new TableColumn<>("Actions");
        colActions.setPrefWidth(120);
        colActions.setCellFactory(tc -> new TableCell<>() {
            final Button edit = new Button("✏");
            final Button del  = new Button("🗑");
            {
                edit.setStyle(Theme.btnSecondary() + "-fx-padding:4 10;-fx-font-size:12;");
                del.setStyle(Theme.btnDanger());
                edit.setOnAction(e -> openForm(getTableView().getItems().get(getIndex())));
                del.setOnAction(e  -> deleteExpense(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                HBox box = new HBox(7, edit, del);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        table.getColumns().addAll(colTitle, colCat, colDate, colAmt, colRecur, colActions);

        // Style header
        table.widthProperty().addListener((obs, o, n) -> {
            for (javafx.scene.Node node : table.lookupAll("TableColumnHeader")) {
                node.setStyle("-fx-background-color:" + Theme.CARD + ";");
            }
        });

        return table;
    }

    private VBox buildForm() {
        formTitle = new Label("✨  New Expense");
        formTitle.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-weight:700;-fx-font-size:15;");

        tfTitle    = styledField("e.g. Coffee");
        tfAmount   = styledField("0.00");
        tfDate     = styledField("2026-03-10");
        tfNotes    = styledField("Optional");
        cbCategory = new ComboBox<>();
        cbCategory.setStyle(Theme.inputStyle());
        cbCategory.setMaxWidth(Double.MAX_VALUE);
        chkRecurring = new CheckBox("Recurring expense");
        chkRecurring.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:13;");

        GridPane grid = new GridPane();
        grid.setHgap(14); grid.setVgap(12);
        grid.add(fg("TITLE *",    tfTitle),    0, 0);
        grid.add(fg("AMOUNT (₹) *", tfAmount), 1, 0);
        grid.add(fg("CATEGORY",   cbCategory), 0, 1);
        grid.add(fg("DATE",       tfDate),     1, 1);
        grid.add(fg("NOTES",      tfNotes),    0, 2);
        VBox recurWrap = new VBox(10, new Label(" "), chkRecurring);
        recurWrap.setStyle("-fx-padding:0;");
        grid.add(recurWrap, 1, 2);
        ColumnConstraints cc = new ColumnConstraints();
        cc.setPercentWidth(50);
        grid.getColumnConstraints().addAll(cc, cc);

        Button saveBtn   = new Button("✅  Save Expense");
        Button cancelBtn = new Button("Cancel");
        saveBtn.setStyle(Theme.btnPrimary());
        cancelBtn.setStyle(Theme.btnSecondary());
        saveBtn.setOnAction(e -> saveExpense());
        cancelBtn.setOnAction(e -> hideForm());

        HBox btnRow = new HBox(12, saveBtn, cancelBtn);

        VBox form = new VBox(16, formTitle, grid, btnRow);
        form.setStyle("-fx-background-color:rgba(108,99,255,0.07);"
                    + "-fx-border-color:rgba(108,99,255,0.28);"
                    + "-fx-border-radius:13;-fx-background-radius:13;"
                    + "-fx-border-width:1;-fx-padding:22;");
        return form;
    }

    private void openForm(Expense e) {
        editing = e;
        cbCategory.getItems().setAll(categories);
        if (e == null) {
            formTitle.setText("✨  New Expense");
            tfTitle.clear(); tfAmount.clear(); tfDate.setText("2026-03-10");
            tfNotes.clear(); chkRecurring.setSelected(false);
            cbCategory.setValue(categories.isEmpty() ? "" : categories.get(0));
        } else {
            formTitle.setText("✏️  Edit Expense");
            tfTitle.setText(e.getTitle());
            tfAmount.setText(String.valueOf(e.getAmount()));
            tfDate.setText(e.getDate());
            tfNotes.setText(e.getNotes() == null ? "" : e.getNotes());
            chkRecurring.setSelected(e.isRecurring());
            cbCategory.setValue(e.getCategory());
        }
        formBox.setVisible(true);
        formBox.setManaged(true);
    }

    private void hideForm() {
        formBox.setVisible(false);
        formBox.setManaged(false);
    }

    private void saveExpense() {
        if (tfTitle.getText().isBlank() || tfAmount.getText().isBlank()) {
            toast("Title and Amount are required", false); return;
        }
        double amt;
        try { amt = Double.parseDouble(tfAmount.getText()); }
        catch (NumberFormatException ex) { toast("Invalid amount", false); return; }

        Expense ex = new Expense(tfTitle.getText(), cbCategory.getValue(), amt,
                tfDate.getText(), tfNotes.getText(), chkRecurring.isSelected());

        new Thread(() -> {
            try {
                if (editing == null) api.createExpense(ex);
                else                 api.updateExpense(editing.getId(), ex);
                Platform.runLater(() -> { hideForm(); refresh(); toast("Expense saved!", true); });
            } catch (Exception e) {
                Platform.runLater(() -> toast("Error: " + e.getMessage(), false));
            }
        }).start();
    }

    private void deleteExpense(Expense e) {
        new Thread(() -> {
            try {
                api.deleteExpense(e.getId());
                Platform.runLater(() -> { refresh(); toast("Expense deleted.", true); });
            } catch (Exception ex) {
                Platform.runLater(() -> toast("Error: " + ex.getMessage(), false));
            }
        }).start();
    }

    private String totalStr() {
        return Theme.fmt(data.stream().mapToDouble(Expense::getAmount).sum());
    }

    // ── helpers ──
    private <S, T> TableColumn<S, T> col(String name, double w) {
        TableColumn<S, T> c = new TableColumn<>(name);
        c.setPrefWidth(w);
        return c;
    }

    private <T> void styleTextCol(TableColumn<Expense, T> col, String color, boolean bold) {
        col.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(T v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(v.toString());
                setStyle("-fx-text-fill:" + color + ";-fx-font-size:13;"
                       + (bold ? "-fx-font-weight:600;" : ""));
            }
        });
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(Theme.inputStyle());
        return tf;
    }

    private VBox fg(String label, javafx.scene.Node field) {
        VBox box = new VBox(6, fieldLabel(label), field);
        return box;
    }
}
