package util;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * LibraryOS — Unified Design System
 * Single source of truth for all colours, fonts, spacing, and animations.
 */
public class ThemeUtil {

    // ── Palette ────────────────────────────────────────────────────
    public static final String BG_PAGE = "#0F1117";
    public static final String BG_SURFACE = "#161B27";
    public static final String BG_CARD = "#1C2333";
    public static final String BG_ELEVATED = "#222B3E";
    public static final String BG_HOVER = "#2A3550";

    public static final String BORDER = "rgba(255,255,255,0.07)";
    public static final String BORDER_FOCUS = "rgba(99,179,237,0.60)";

    public static final String GOLD = "#C9A84C";
    public static final String GOLD_LIGHT = "#E8C96A";
    public static final String BLUE = "#63B3ED";
    public static final String BLUE_DARK = "#2B6CB0";
    public static final String GREEN = "#68D391";
    public static final String GREEN_DARK = "#276749";
    public static final String RED = "#FC8181";
    public static final String RED_DARK = "#9B2C2C";
    public static final String AMBER = "#F6AD55";
    public static final String PURPLE = "#B794F4";

    public static final String TEXT_PRIMARY = "#F0F4FF";
    public static final String TEXT_SECONDARY = "rgba(240,244,255,0.55)";
    public static final String TEXT_MUTED = "rgba(240,244,255,0.30)";

    // ── Typography ─────────────────────────────────────────────────
    public static final String FONT_DISPLAY = "Georgia";
    public static final String FONT_BODY = "Segoe UI";

    public static Font displayFont(double size) {
        return Font.font(FONT_DISPLAY, FontWeight.BOLD, size);
    }

    public static Font bodyFont(double size) {
        return Font.font(FONT_BODY, FontWeight.NORMAL, size);
    }

    public static Font mediumFont(double size) {
        return Font.font(FONT_BODY, FontWeight.MEDIUM, size);
    }

    // ── Style builders ─────────────────────────────────────────────
    public static String cardStyle() {
        return "-fx-background-color:" + BG_CARD + ";" +
                "-fx-background-radius:16;" +
                "-fx-border-color:" + BORDER + ";" +
                "-fx-border-radius:16;" +
                "-fx-border-width:1;";
    }

    public static String inputStyle() {
        return "-fx-background-color:rgba(255,255,255,0.05);" +
                "-fx-background-radius:10;" +
                "-fx-border-color:rgba(255,255,255,0.10);" +
                "-fx-border-radius:10;" +
                "-fx-border-width:1;" +
                "-fx-text-fill:" + TEXT_PRIMARY + ";" +
                "-fx-prompt-text-fill:" + TEXT_MUTED + ";" +
                "-fx-padding:11 14 11 14;" +
                "-fx-font-size:13.5px;";
    }

    public static String inputFocusStyle() {
        return "-fx-background-color:rgba(99,179,237,0.07);" +
                "-fx-background-radius:10;" +
                "-fx-border-color:" + BORDER_FOCUS + ";" +
                "-fx-border-radius:10;" +
                "-fx-border-width:1;" +
                "-fx-text-fill:" + TEXT_PRIMARY + ";" +
                "-fx-prompt-text-fill:" + TEXT_MUTED + ";" +
                "-fx-padding:11 14 11 14;" +
                "-fx-font-size:13.5px;";
    }

    public static String btnPrimary() {
        return "-fx-background-color:linear-gradient(to right," + GOLD + "," + GOLD_LIGHT + ");" +
                "-fx-background-radius:10;" +
                "-fx-text-fill:#0F1117;" +
                "-fx-font-weight:bold;" +
                "-fx-font-size:13.5px;" +
                "-fx-cursor:hand;" +
                "-fx-padding:11 22 11 22;";
    }

    public static String btnSecondary() {
        return "-fx-background-color:transparent;" +
                "-fx-background-radius:10;" +
                "-fx-border-color:rgba(255,255,255,0.15);" +
                "-fx-border-radius:10;" +
                "-fx-border-width:1;" +
                "-fx-text-fill:" + TEXT_SECONDARY + ";" +
                "-fx-font-size:13.5px;" +
                "-fx-cursor:hand;" +
                "-fx-padding:10 22 10 22;";
    }

    public static String btnDanger() {
        return "-fx-background-color:rgba(252,129,129,0.12);" +
                "-fx-background-radius:10;" +
                "-fx-border-color:rgba(252,129,129,0.35);" +
                "-fx-border-radius:10;" +
                "-fx-border-width:1;" +
                "-fx-text-fill:" + RED + ";" +
                "-fx-font-size:13px;" +
                "-fx-cursor:hand;" +
                "-fx-padding:9 18 9 18;";
    }

    public static String btnInfo() {
        return "-fx-background-color: #17a2b8; -fx-text-fill: white;";
    }

    public static String btnSuccess() {
        return "-fx-background-color:rgba(104,211,145,0.12);" +
                "-fx-background-radius:10;" +
                "-fx-border-color:rgba(104,211,145,0.35);" +
                "-fx-border-radius:10;" +
                "-fx-border-width:1;" +
                "-fx-text-fill:" + GREEN + ";" +
                "-fx-font-size:13px;" +
                "-fx-cursor:hand;" +
                "-fx-padding:9 18 9 18;";
    }

    public static String topBarStyle() {
        return "-fx-background-color:" + BG_SURFACE + ";" +
                "-fx-border-color:transparent transparent " + BORDER + " transparent;" +
                "-fx-border-width:0 0 1 0;" +
                "-fx-padding:14 24 14 24;";
    }

    public static String tableStyle() {
        return "-fx-background-color:" + BG_CARD + ";" +
                "-fx-background-radius:12;" +
                "-fx-border-color:" + BORDER + ";" +
                "-fx-border-radius:12;" +
                "-fx-border-width:1;" +
                "-fx-table-cell-border-color:rgba(255,255,255,0.04);" +
                "-fx-table-header-border-color:rgba(255,255,255,0.07);";
    }

    // ── Badge / Tag ─────────────────────────────────────────────────
    public static Label badge(String text, String bg, String fg) {
        Label l = new Label(text);
        l.setFont(Font.font(FONT_BODY, 10.5));
        l.setStyle(
                "-fx-background-color:" + bg + ";" +
                        "-fx-background-radius:5;" +
                        "-fx-text-fill:" + fg + ";" +
                        "-fx-padding:3 8 3 8;" +
                        "-fx-font-weight:bold;");
        return l;
    }

    public static Label badgeSuccess(String text) {
        return badge(text, "rgba(104,211,145,0.15)", GREEN);
    }

    public static Label badgeDanger(String text) {
        return badge(text, "rgba(252,129,129,0.15)", RED);
    }

    public static Label badgeWarning(String text) {
        return badge(text, "rgba(246,173,85,0.15)", AMBER);
    }

    public static Label badgeInfo(String text) {
        return badge(text, "rgba(99,179,237,0.15)", BLUE);
    }

    public static Label badgeGold(String text) {
        return badge(text, "rgba(201,168,76,0.18)", GOLD_LIGHT);
    }

    // ── KPI Card ────────────────────────────────────────────────────
    public static VBox kpiCard(String label, String value, String accent) {
        Label lbl = new Label(label.toUpperCase());
        lbl.setFont(Font.font(FONT_BODY, 10.5));
        lbl.setTextFill(Color.web(TEXT_MUTED));
        lbl.setStyle("-fx-letter-spacing:0.8px;");

        Label val = new Label(value);
        val.setFont(Font.font(FONT_DISPLAY, FontWeight.BOLD, 26));
        val.setTextFill(Color.web(accent));

        VBox card = new VBox(6, lbl, val);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.setStyle(
                "-fx-background-color:" + BG_ELEVATED + ";" +
                        "-fx-background-radius:14;" +
                        "-fx-border-color:rgba(255,255,255,0.06);" +
                        "-fx-border-radius:14;" +
                        "-fx-border-width:1;" +
                        "-fx-border-left-color:" + accent + ";" +
                        "-fx-border-left-width:3;");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // ── Input helper ────────────────────────────────────────────────
    public static void styleInput(TextField tf) {
        tf.setStyle(inputStyle());
        tf.focusedProperty().addListener((o, old, now) -> tf.setStyle(now ? inputFocusStyle() : inputStyle()));
    }

    public static void styleInput(PasswordField pf) {
        pf.setStyle(inputStyle());
        pf.focusedProperty().addListener((o, old, now) -> pf.setStyle(now ? inputFocusStyle() : inputStyle()));
    }

    public static void styleCombo(ComboBox<?> cb) {
        cb.setStyle(inputStyle() + "-fx-background-color:rgba(255,255,255,0.05);");
    }

    // ── Button helpers ───────────────────────────────────────────────
    public static void hoverScale(Button btn) {
        btn.setOnMouseEntered(e -> {
            ScaleTransition sc = new ScaleTransition(Duration.millis(120), btn);
            sc.setToX(1.03);
            sc.setToY(1.03);
            sc.play();
        });
        btn.setOnMouseExited(e -> {
            ScaleTransition sc = new ScaleTransition(Duration.millis(120), btn);
            sc.setToX(1.0);
            sc.setToY(1.0);
            sc.play();
        });
        btn.setOnMousePressed(e -> {
            ScaleTransition sc = new ScaleTransition(Duration.millis(70), btn);
            sc.setToX(0.96);
            sc.setToY(0.96);
            sc.play();
        });
        btn.setOnMouseReleased(e -> {
            ScaleTransition sc = new ScaleTransition(Duration.millis(70), btn);
            sc.setToX(1.0);
            sc.setToY(1.0);
            sc.play();
        });
    }

    // ── Animations ───────────────────────────────────────────────────
    public static void fadeIn(Node node, double delayMs) {
        node.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(400), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.setDelay(Duration.millis(delayMs));
        ft.play();
    }

    public static void slideUp(Node node, double delayMs) {
        node.setOpacity(0);
        node.setTranslateY(18);
        FadeTransition ft = new FadeTransition(Duration.millis(450), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.setDelay(Duration.millis(delayMs));
        TranslateTransition tt = new TranslateTransition(Duration.millis(450), node);
        tt.setFromY(18);
        tt.setToY(0);
        tt.setDelay(Duration.millis(delayMs));
        tt.setInterpolator(Interpolator.SPLINE(0.22, 1.0, 0.36, 1.0));
        new ParallelTransition(ft, tt).play();
    }

    public static void shake(Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(55), node);
        tt.setByX(9);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setOnFinished(e -> node.setTranslateX(0));
        tt.play();
    }

    public static void staggerChildren(Pane container, double baseDelay) {
        double d = baseDelay;
        for (Node child : container.getChildren()) {
            slideUp(child, d);
            d += 50;
        }
    }

    // ── Section label ────────────────────────────────────────────────
    public static Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font(FONT_BODY, FontWeight.NORMAL, 11));
        l.setTextFill(Color.web(TEXT_MUTED));
        l.setStyle(
                "-fx-letter-spacing:1.2px;" +
                        "-fx-padding:0 0 8 0;" +
                        "-fx-border-color:transparent transparent rgba(255,255,255,0.06) transparent;" +
                        "-fx-border-width:0 0 1 0;");
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }

    // ── Page root ────────────────────────────────────────────────────
    public static BorderPane pageRoot() {
        BorderPane bp = new BorderPane();
        bp.setStyle("-fx-background-color:" + BG_PAGE + ";");
        return bp;
    }

    // ── Separator ────────────────────────────────────────────────────
    public static Region hSep() {
        Region r = new Region();
        r.setPrefHeight(1);
        r.setMaxWidth(Double.MAX_VALUE);
        r.setStyle("-fx-background-color:rgba(255,255,255,0.06);");
        return r;
    }

    // ── Message helper ───────────────────────────────────────────────
    public static void showMsg(Label msg, String text, boolean error) {
        msg.setText(text);
        msg.setTextFill(Color.web(error ? RED : GREEN));
        msg.setPadding(new Insets(9, 12, 9, 12));
        msg.setStyle(
                "-fx-background-color:" + (error ? "rgba(252,129,129,0.10)" : "rgba(104,211,145,0.10)") + ";" +
                        "-fx-background-radius:9;" +
                        "-fx-border-color:" + (error ? "rgba(252,129,129,0.25)" : "rgba(104,211,145,0.25)") + ";" +
                        "-fx-border-radius:9;" +
                        "-fx-border-width:1;");
        FadeTransition ft = new FadeTransition(Duration.millis(250), msg);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }
}