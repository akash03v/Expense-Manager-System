package com.expenseflow.ui;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.util.Duration;

public abstract class ViewBase {

    protected final StackPane viewRoot;
    protected final ScrollPane scroll;
    protected final VBox contentRoot;

    private final Label toastLabel = new Label();
    private final HBox  toastBox   = new HBox(toastLabel);

    protected ViewBase() {
        contentRoot = new VBox(24);
        contentRoot.setPadding(new Insets(26));
        contentRoot.setStyle("-fx-background-color:" + Theme.BG + ";");

        scroll = new ScrollPane(contentRoot);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:" + Theme.BG + ";"
                      + "-fx-background:" + Theme.BG + ";"
                      + "-fx-border-color:transparent;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        toastLabel.setStyle("-fx-font-size:12;-fx-font-weight:600;");
        toastBox.setAlignment(Pos.CENTER);
        toastBox.setPadding(new Insets(7, 16, 7, 16));
        toastBox.setMaxWidth(320);
        toastBox.setMaxHeight(40);
        toastBox.setVisible(false);
        toastBox.setStyle("-fx-background-radius:8;-fx-border-radius:8;-fx-border-width:1;");
        StackPane.setAlignment(toastBox, Pos.TOP_RIGHT);
        StackPane.setMargin(toastBox, new Insets(16, 22, 0, 0));

        viewRoot = new StackPane(scroll, toastBox);
        viewRoot.setStyle("-fx-background-color:" + Theme.BG + ";");
    }

    public StackPane getView() { return viewRoot; }

    public abstract void refresh();

    protected void toast(String msg, boolean ok) {
        Platform.runLater(() -> {
            String c   = ok ? Theme.SUCCESS : Theme.DANGER;
            String bg  = ok ? "rgba(67,233,123,0.12)"  : "rgba(255,71,87,0.12)";
            String brd = ok ? "rgba(67,233,123,0.3)"   : "rgba(255,71,87,0.3)";
            toastLabel.setText((ok ? "✓  " : "⚠  ") + msg);
            toastLabel.setStyle("-fx-font-size:12;-fx-font-weight:600;-fx-text-fill:" + c + ";");
            toastBox.setStyle("-fx-background-color:" + bg + ";"
                            + "-fx-border-color:" + brd + ";"
                            + "-fx-background-radius:8;-fx-border-radius:8;-fx-border-width:1;");
            toastBox.setVisible(true);
            toastBox.setOpacity(1.0);

            FadeTransition ft = new FadeTransition(Duration.seconds(2.5), toastBox);
            ft.setDelay(Duration.seconds(1.5));
            ft.setFromValue(1.0);
            ft.setToValue(0.0);
            ft.setOnFinished(e -> toastBox.setVisible(false));
            ft.play();
        });
    }

    protected Label pageTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-size:26;-fx-font-weight:800;");
        return l;
    }

    protected Label subtitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:13;");
        return l;
    }

    protected Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:11;-fx-font-weight:700;");
        return l;
    }

    protected VBox statCard(String icon, String value, String label, String color) {
        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size:18;");
        Label vl = new Label(value);
        vl.setStyle("-fx-text-fill:" + Theme.TEXT + ";-fx-font-size:22;-fx-font-weight:800;");
        Label lb = new Label(label);
        lb.setStyle("-fx-text-fill:" + Theme.MUTED + ";-fx-font-size:12;");

        VBox iconBox = new VBox(ic);
        iconBox.setAlignment(Pos.CENTER);
        iconBox.setPrefSize(40, 40);
        iconBox.setStyle("-fx-background-color:" + color + "22;"
                       + "-fx-background-radius:11;");

        VBox card = new VBox(10, iconBox, vl, lb);
        card.setStyle(Theme.cardStyle());
        card.setPrefWidth(160);
        return card;
    }

    protected StackPane progressBar(double pct, String color) {
        String c = pct >= 100 ? Theme.DANGER : pct >= 80 ? Theme.WARN : color;
        double w = Math.min(pct, 100) / 100.0;

        Pane fill = new Pane();
        fill.setStyle("-fx-background-color:" + c + ";-fx-background-radius:99;");
        fill.setPrefHeight(8);

        Pane back = new Pane();
        back.setStyle("-fx-background-color:#1e2535;-fx-background-radius:99;");
        back.setPrefHeight(8);

        StackPane sp = new StackPane(back, fill);
        fill.prefWidthProperty().bind(back.widthProperty().multiply(w));
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        return sp;
    }

    protected Label catBadge(String cat) {
        String col = Theme.catColor(cat);
        Label l = new Label(Theme.catIcon(cat) + "  " + cat);
        l.setStyle("-fx-background-color:" + col + "22;"
                 + "-fx-text-fill:" + col + ";"
                 + "-fx-background-radius:20;"
                 + "-fx-padding:3 12;"
                 + "-fx-font-size:12;-fx-font-weight:600;");
        return l;
    }
}
