package util;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import controller.*;

public class SidebarFactory {

    public static VBox createSidebar(Stage stage, String activeItem) {
        VBox sidebar = new VBox(4);
        sidebar.setPrefWidth(220);
        sidebar.setMinWidth(220);
        sidebar.setPadding(new Insets(0));
        sidebar.setStyle(
                "-fx-background-color:" + ThemeUtil.BG_SURFACE + ";" +
                        "-fx-border-color:transparent " + ThemeUtil.BORDER + " transparent transparent;" +
                        "-fx-border-width:0 1 0 0;");

        // ── Logo area ──────────────────────────────────────────────
        VBox logoArea = new VBox(4);
        logoArea.setPadding(new Insets(24, 20, 20, 20));
        logoArea.setStyle(
                "-fx-border-color:transparent transparent " + ThemeUtil.BORDER + " transparent;" +
                        "-fx-border-width:0 0 1 0;");

        Label logoIcon = new Label("📚");
        logoIcon.setFont(Font.font(22));

        Label logoText = new Label("LibraryOS");
        logoText.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 16));
        logoText.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        Label logoSub = new Label("MANAGEMENT PORTAL");
        logoSub.setFont(Font.font(ThemeUtil.FONT_BODY, 9));
        logoSub.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        logoSub.setStyle("-fx-letter-spacing:1px;");

        HBox logoRow = new HBox(10, logoIcon, new VBox(2, logoText, logoSub));
        logoRow.setAlignment(Pos.CENTER_LEFT);
        logoArea.getChildren().add(logoRow);

        // ── Nav section ────────────────────────────────────────────
        VBox nav = new VBox(2);
        nav.setPadding(new Insets(16, 10, 16, 10));
        VBox.setVgrow(nav, Priority.ALWAYS);

        Label navLabel = new Label("NAVIGATION");
        navLabel.setFont(Font.font(ThemeUtil.FONT_BODY, 9.5));
        navLabel.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        navLabel.setStyle("-fx-letter-spacing:1px; -fx-padding: 0 0 8 8;");
        nav.getChildren().add(navLabel);

        nav.getChildren().addAll(
                navBtn("📊", "Dashboard", "dashboard", activeItem, stage),
                navBtn("📚", "Books", "books", activeItem, stage),
                navBtn("👤", "Members", "members", activeItem, stage),
                navBtn("🔄", "Issue/Return", "issue", activeItem, stage),
                navBtn("💳", "Payments", "payment", activeItem, stage),
                navBtn("🔔", "Reports", "reports", activeItem, stage));

        // ── Bottom ─────────────────────────────────────────────────
        VBox bottom = new VBox(8);
        bottom.setPadding(new Insets(12, 10, 20, 10));
        bottom.setStyle(
                "-fx-border-color:" + ThemeUtil.BORDER + " transparent transparent transparent;" +
                        "-fx-border-width:1 0 0 0;");

        Button logoutBtn = new Button("⬤  Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
        logoutBtn.setStyle(
                "-fx-background-color:rgba(252,129,129,0.08);" +
                        "-fx-background-radius:10;" +
                        "-fx-border-color:rgba(252,129,129,0.20);" +
                        "-fx-border-radius:10;" +
                        "-fx-border-width:1;" +
                        "-fx-text-fill:" + ThemeUtil.RED + ";" +
                        "-fx-cursor:hand;" +
                        "-fx-padding:10 14 10 14;");
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle(
                "-fx-background-color:rgba(252,129,129,0.16);" +
                        "-fx-background-radius:10;" +
                        "-fx-border-color:rgba(252,129,129,0.40);" +
                        "-fx-border-radius:10;-fx-border-width:1;" +
                        "-fx-text-fill:" + ThemeUtil.RED + ";-fx-cursor:hand;-fx-padding:10 14 10 14;"));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle(
                "-fx-background-color:rgba(252,129,129,0.08);" +
                        "-fx-background-radius:10;" +
                        "-fx-border-color:rgba(252,129,129,0.20);" +
                        "-fx-border-radius:10;-fx-border-width:1;" +
                        "-fx-text-fill:" + ThemeUtil.RED + ";-fx-cursor:hand;-fx-padding:10 14 10 14;"));
        logoutBtn.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.CONFIRMATION);
            a.setTitle("Logout");
            a.setHeaderText(null);
            a.setContentText("Are you sure you want to logout?");
            a.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK)
                    new LoginController().show(stage);
            });
        });
        bottom.getChildren().add(logoutBtn);

        sidebar.getChildren().addAll(logoArea, nav, bottom);

        // ── Entrance animation ─────────────────────────────────────
        sidebar.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(400), sidebar);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.setDelay(Duration.millis(60));
        ft.play();

        return sidebar;
    }

    private static Button navBtn(String icon, String label, String key,
            String activeKey, Stage stage) {
        boolean isActive = key.equalsIgnoreCase(activeKey);

        Button btn = new Button(icon + "  " + label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setFont(Font.font(ThemeUtil.FONT_BODY, isActive ? FontWeight.MEDIUM : FontWeight.NORMAL, 13.5));
        btn.setCursor(javafx.scene.Cursor.HAND);

        String base = isActive
                ? "-fx-background-color:" + ThemeUtil.BG_HOVER + ";" +
                        "-fx-background-radius:10;" +
                        "-fx-text-fill:" + ThemeUtil.TEXT_PRIMARY + ";" +
                        "-fx-padding:11 14 11 14;" +
                        "-fx-alignment:CENTER-LEFT;" +
                        "-fx-border-color:" + ThemeUtil.GOLD + ";" +
                        "-fx-border-width:0 0 0 3;" +
                        "-fx-border-radius:0 10 10 0;"
                : "-fx-background-color:transparent;" +
                        "-fx-background-radius:10;" +
                        "-fx-text-fill:" + ThemeUtil.TEXT_SECONDARY + ";" +
                        "-fx-padding:11 14 11 17;" +
                        "-fx-alignment:CENTER-LEFT;";

        btn.setStyle(base);

        if (!isActive) {
            btn.setOnMouseEntered(e -> btn.setStyle(
                    "-fx-background-color:" + ThemeUtil.BG_ELEVATED + ";" +
                            "-fx-background-radius:10;" +
                            "-fx-text-fill:" + ThemeUtil.TEXT_PRIMARY + ";" +
                            "-fx-padding:11 14 11 17;" +
                            "-fx-alignment:CENTER-LEFT;"));
            btn.setOnMouseExited(e -> btn.setStyle(base));
        }

        // Navigation wiring
        btn.setOnAction(e -> navigate(key, stage));
        return btn;
    }

    private static void navigate(String key, Stage stage) {
        switch (key) {
            case "dashboard" -> new DashboardController().showDashboard(stage);
            case "books" -> new BooksController().showBooksPage(stage);
            case "members" -> new MembersController().showMembersPage(stage);
            case "issue" -> new IssueController().showIssuePage(stage);
            case "payment" -> new PaymentController().showPaymentPage(stage);
            case "reports" -> {
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Reports");
                a.setContentText("Coming soon.");
                a.show();
            }
        }
    }
}