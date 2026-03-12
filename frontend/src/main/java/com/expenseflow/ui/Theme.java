package com.expenseflow.ui;

import javafx.scene.paint.Color;

/**
 * Centralised colour palette — mirrors the React version's T / CAT_COLORS constants.
 */
public final class Theme {

    private Theme() {}

    public static final String BG        = "#0a0e1a";
    public static final String SIDEBAR   = "#080c16";
    public static final String CARD      = "#111827";
    public static final String BORDER    = "#1e2535";
    public static final String ACCENT    = "#6C63FF";
    public static final String ACCENT2   = "#FF6584";
    public static final String SUCCESS   = "#43E97B";
    public static final String WARN      = "#F7B731";
    public static final String DANGER    = "#FF4757";
    public static final String TEXT      = "#F0F2F5";
    public static final String MUTED     = "#8B949E";
    public static final String DIM       = "#4A5568";
    public static final String INPUT_BG  = "#1a2035";
    public static final String INPUT_BD  = "#2a3555";

    public static final java.util.Map<String, String> CAT_COLORS = new java.util.LinkedHashMap<>();
    public static final java.util.Map<String, String> CAT_ICONS  = new java.util.LinkedHashMap<>();

    static {
        CAT_COLORS.put("Food & Dining",  "#FF6B6B");
        CAT_COLORS.put("Transportation", "#4ECDC4");
        CAT_COLORS.put("Housing",        "#45B7D1");
        CAT_COLORS.put("Entertainment",  "#96CEB4");
        CAT_COLORS.put("Shopping",       "#FFB347");
        CAT_COLORS.put("Healthcare",     "#DDA0DD");
        CAT_COLORS.put("Education",      "#98D8C8");
        CAT_COLORS.put("Utilities",      "#F7DC6F");
        CAT_COLORS.put("Travel",         "#82E0AA");
        CAT_COLORS.put("Other",          "#AEB6BF");

        CAT_ICONS.put("Food & Dining",  "🍽");
        CAT_ICONS.put("Transportation", "🚗");
        CAT_ICONS.put("Housing",        "🏠");
        CAT_ICONS.put("Entertainment",  "🎬");
        CAT_ICONS.put("Shopping",       "🛍");
        CAT_ICONS.put("Healthcare",     "💊");
        CAT_ICONS.put("Education",      "📚");
        CAT_ICONS.put("Utilities",      "⚡");
        CAT_ICONS.put("Travel",         "✈");
        CAT_ICONS.put("Other",          "📦");
    }

    public static String catColor(String cat) {
        return CAT_COLORS.getOrDefault(cat, ACCENT);
    }

    public static String catIcon(String cat) {
        return CAT_ICONS.getOrDefault(cat, "📦");
    }

    /** Format number as Indian Rupee e.g. ₹1,23,456 */
    public static String fmt(double v) {
        return "₹" + String.format("%,.0f", v);
    }

    // ── Inline CSS snippets used by multiple views ──

    public static String cardStyle() {
        return "-fx-background-color:" + CARD + ";"
             + "-fx-border-color:" + BORDER + ";"
             + "-fx-border-radius:12;"
             + "-fx-background-radius:12;"
             + "-fx-border-width:1;"
             + "-fx-padding:18;";
    }

    public static String inputStyle() {
        return "-fx-background-color:" + INPUT_BG + ";"
             + "-fx-border-color:" + INPUT_BD + ";"
             + "-fx-border-radius:8;"
             + "-fx-background-radius:8;"
             + "-fx-border-width:1;"
             + "-fx-text-fill:" + TEXT + ";"
             + "-fx-prompt-text-fill:" + MUTED + ";"
             + "-fx-padding:9 13;"
             + "-fx-font-size:13;";
    }

    public static String btnPrimary() {
        return "-fx-background-color:linear-gradient(to bottom right,#6C63FF,#8b7cf6);"
             + "-fx-text-fill:white;"
             + "-fx-font-weight:bold;"
             + "-fx-background-radius:9;"
             + "-fx-padding:9 20;"
             + "-fx-font-size:13;"
             + "-fx-cursor:hand;";
    }

    public static String btnSecondary() {
        return "-fx-background-color:" + INPUT_BG + ";"
             + "-fx-border-color:" + INPUT_BD + ";"
             + "-fx-border-radius:9;"
             + "-fx-background-radius:9;"
             + "-fx-border-width:1;"
             + "-fx-text-fill:" + MUTED + ";"
             + "-fx-padding:9 16;"
             + "-fx-font-size:13;"
             + "-fx-cursor:hand;";
    }

    public static String btnDanger() {
        return "-fx-background-color:rgba(255,71,87,0.1);"
             + "-fx-border-color:rgba(255,71,87,0.35);"
             + "-fx-border-radius:7;"
             + "-fx-background-radius:7;"
             + "-fx-border-width:1;"
             + "-fx-text-fill:" + DANGER + ";"
             + "-fx-padding:5 12;"
             + "-fx-font-size:12;"
             + "-fx-cursor:hand;";
    }
}
