package com.expenseflow.ui;

import com.expenseflow.service.ApiService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

/**
 * Main JavaFX application — builds the chrome (title bar + sidebar + content area)
 * then swaps content panes as the user clicks nav items.
 */
public class MainApp extends Application {

    private final ApiService api = new ApiService();
    private BorderPane root;
    private StackPane contentArea;
    private Label pageLabel;

    // Keep references so we can refresh them
    private DashboardView dashboardView;
    private ExpensesView  expensesView;
    private BudgetsView   budgetsView;
    private CategoriesView categoriesView;
    private ReportsView   reportsView;

    private Button activeNavBtn;

    @Override
    public void start(Stage stage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color:" + Theme.BG + ";");

        // ── Top title-bar chrome (traffic lights) ──
        root.setTop(buildTitleBar());

        // ── Left sidebar ──
        root.setLeft(buildSidebar());

        // ── Main content wrapper ──
        VBox mainWrapper = new VBox();
        mainWrapper.setStyle("-fx-background-color:" + Theme.BG + ";");

        // header bar
        HBox header = buildHeader();
        mainWrapper.getChildren().add(header);

        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color:" + Theme.BG + ";");
        VBox.setVgrow(contentArea, Priority.ALWAYS);
        mainWrapper.getChildren().add(contentArea);

        root.setCenter(mainWrapper);

        // Build all views once
        dashboardView  = new DashboardView(api, () -> navigate("Expenses"));
        expensesView   = new ExpensesView(api);
        budgetsView    = new BudgetsView(api);
        categoriesView = new CategoriesView(api);
        reportsView    = new ReportsView(api);

        // Start on Dashboard
        navigate("Dashboard");

        Scene scene = new Scene(root, 1200, 750);
        stage.setScene(scene);
        stage.setTitle("💸 ExpenseFlow");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    // ── Title bar with macOS-style dots ──
    private HBox buildTitleBar() {
        HBox bar = new HBox(8);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 16, 10, 16));
        bar.setStyle("-fx-background-color:#0d111f;"
                   + "-fx-border-color:" + Theme.BORDER + ";"
                   + "-fx-border-width:0 0 1 0;");

        for (String col : new String[]{"#FF5F57", "#FFBD2E", "#28CA42"}) {
            Circle dot = new Circle(6);
            dot.setFill(Color.web(col));
            bar.getChildren().add(dot);
        }

        Label title = new Label("💸  ExpenseFlow");
        title.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:13;-fx-font-weight:600;");
        HBox.setMargin(title, new Insets(0, 0, 0, 12));
        bar.getChildren().add(title);
        return bar;
    }

    // ── Left sidebar ──
    private VBox buildSidebar() {
        VBox sidebar = new VBox(2);
        sidebar.setPrefWidth(230);
        sidebar.setPadding(new Insets(18, 10, 18, 10));
        sidebar.setStyle("-fx-background-color:" + Theme.SIDEBAR + ";"
                       + "-fx-border-color:" + Theme.BORDER + ";"
                       + "-fx-border-width:0 1 0 0;");

        // Logo row
        Label logo = new Label("💸  ExpenseFlow");
        logo.setStyle("-fx-text-fill:white;-fx-font-size:16;-fx-font-weight:800;-fx-padding:0 8 20 8;");
        sidebar.getChildren().add(logo);

        // Nav items
        String[][] nav = {{"📊", "Dashboard"}, {"🧾", "Expenses"},
                          {"🐷", "Budgets"},   {"🏷", "Categories"}, {"📈", "Reports"}};
        for (String[] item : nav) {
            Button btn = navButton(item[0] + "  " + item[1], item[1]);
            sidebar.getChildren().add(btn);
        }

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        // Sign out
        Button signOut = new Button("↩  Sign Out");
        signOut.setStyle(Theme.btnSecondary());
        signOut.setMaxWidth(Double.MAX_VALUE);
        signOut.setOnAction(e -> Platform.exit());
        sidebar.getChildren().add(signOut);

        return sidebar;
    }

    private Button navButton(String text, String pageName) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(inactiveNav());
        btn.setOnAction(e -> navigate(pageName));
        return btn;
    }

    private HBox buildHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 22, 12, 22));
        header.setStyle("-fx-background-color:rgba(10,14,26,0.96);"
                      + "-fx-border-color:" + Theme.BORDER + ";"
                      + "-fx-border-width:0 0 1 0;");
        pageLabel = new Label("DASHBOARD");
        pageLabel.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:11;-fx-font-weight:700;");
        header.getChildren().add(pageLabel);
        return header;
    }

    // ── Navigation ──
    void navigate(String page) {
        pageLabel.setText(page.toUpperCase());

        // Update nav button styling
        if (activeNavBtn != null) activeNavBtn.setStyle(inactiveNav());
        // Find button for this page
        VBox sidebar = (VBox) root.getLeft();
        for (javafx.scene.Node n : sidebar.getChildren()) {
            if (n instanceof Button b && b.getText().contains(page)) {
                b.setStyle(activeNav());
                activeNavBtn = b;
                break;
            }
        }

        contentArea.getChildren().clear();
        switch (page) {
            case "Dashboard"  -> { dashboardView.refresh();  contentArea.getChildren().add(dashboardView.getView()); }
            case "Expenses"   -> { expensesView.refresh();   contentArea.getChildren().add(expensesView.getView()); }
            case "Budgets"    -> { budgetsView.refresh();    contentArea.getChildren().add(budgetsView.getView()); }
            case "Categories" -> { categoriesView.refresh(); contentArea.getChildren().add(categoriesView.getView()); }
            case "Reports"    -> { reportsView.refresh();    contentArea.getChildren().add(reportsView.getView()); }
        }
    }

    private String inactiveNav() {
        return "-fx-background-color:transparent;"
             + "-fx-text-fill:" + Theme.MUTED + ";"
             + "-fx-font-size:13;-fx-font-weight:600;"
             + "-fx-padding:10 12;-fx-cursor:hand;"
             + "-fx-border-color:transparent;"
             + "-fx-border-width:0 0 0 3;"
             + "-fx-alignment:center-left;"
             + "-fx-background-radius:8;"
             + "-fx-border-radius:8;";
    }

    private String activeNav() {
        return "-fx-background-color:rgba(108,99,255,0.16);"
             + "-fx-text-fill:" + Theme.ACCENT + ";"
             + "-fx-font-size:13;-fx-font-weight:600;"
             + "-fx-padding:10 12;-fx-cursor:hand;"
             + "-fx-border-color:" + Theme.ACCENT + ";"
             + "-fx-border-width:0 0 0 3;"
             + "-fx-alignment:center-left;"
             + "-fx-background-radius:8;"
             + "-fx-border-radius:8;";
    }

    public static void main(String[] args) {
        launch(args);
    }
}
