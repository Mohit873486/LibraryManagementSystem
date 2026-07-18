package controller;

import db.DBConnection;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import util.SidebarFactory;
import util.ThemeUtil;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

public class DashboardController {

    public void showDashboard(Stage stage) {
        stage.setTitle("LibraryOS — Dashboard");
        stage.setMaximized(true);

        BorderPane root = ThemeUtil.pageRoot();
        root.setLeft(SidebarFactory.createSidebar(stage, "dashboard"));

        ScrollPane scroll = new ScrollPane(buildContent(stage));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";-fx-background:transparent;");
        root.setCenter(scroll);

        Scene scene = new Scene(root);
        try {
            var cssUrl = getClass().getResource("/style/style.css");
            if (cssUrl != null)
                scene.getStylesheets().add(cssUrl.toExternalForm());
        } catch (Exception ignored) {
        }

        stage.setScene(scene);
        stage.show();
    }

    // ── Main content ───────────────────────────────────────────────
    private VBox buildContent(Stage stage) {
        VBox content = new VBox(28);
        content.setPadding(new Insets(32, 36, 40, 36));
        content.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";");

        content.getChildren().addAll(
                buildTopBar(stage),
                buildKpiRow(),
                buildChartsRow(),
                buildRecentTable(),
                buildQuickActions(stage));

        ThemeUtil.staggerChildren(content, 50);
        return content;
    }

    // ── Top bar with functional notification bell ──────────────────
    private HBox buildTopBar(Stage stage) {
        Label title = new Label("Dashboard");
        title.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 28));
        title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        String today = LocalDate.now()
                .getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + ", " + LocalDate.now();
        Label dateLabel = new Label(today);
        dateLabel.setFont(Font.font(ThemeUtil.FONT_BODY, 12));
        dateLabel.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));

        VBox titleBox = new VBox(3, title, dateLabel);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        int unread = safeQuery("SELECT COUNT(*) FROM Notifications WHERE is_read=0");
        Button notifBtn = new Button("🔔");
        notifBtn.setFont(Font.font(16));
        notifBtn.setStyle(
                "-fx-background-color:" + ThemeUtil.BG_CARD + ";" +
                        "-fx-background-radius:12;" +
                        "-fx-border-color:" + ThemeUtil.BORDER + ";" +
                        "-fx-border-radius:12;-fx-border-width:1;" +
                        "-fx-cursor:hand;-fx-padding:10 14 10 14;");

        // ── Functional notification panel ──────────────────────────
        notifBtn.setOnAction(e -> showNotificationPanel(stage, notifBtn));

        StackPane notifWrap = new StackPane(notifBtn);
        if (unread > 0) {
            Label dot = new Label(String.valueOf(unread));
            dot.setFont(Font.font(ThemeUtil.FONT_BODY, FontWeight.BOLD, 9));
            dot.setTextFill(Color.web("#0F1117"));
            dot.setStyle(
                    "-fx-background-color:" + ThemeUtil.RED + ";" +
                            "-fx-background-radius:8;-fx-padding:1 5 1 5;");
            StackPane.setAlignment(dot, Pos.TOP_RIGHT);
            StackPane.setMargin(dot, new Insets(-4, -4, 0, 0));
            notifWrap.getChildren().add(dot);
        }

        HBox bar = new HBox(16, titleBox, spacer, notifWrap);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void showNotificationPanel(Stage owner, Button notifBtn) {
        Stage popup = new Stage();
        popup.initOwner(owner);
        popup.initModality(Modality.NONE);
        popup.setTitle("Notifications");

        VBox listBox = new VBox(0);
        listBox.setStyle("-fx-background-color:" + ThemeUtil.BG_CARD + ";");

        Label heading = new Label("Notifications");
        heading.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 16));
        heading.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));
        heading.setPadding(new Insets(16, 16, 12, 16));
        listBox.getChildren().add(heading);
        listBox.getChildren().add(ThemeUtil.hSep());

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT message, is_read, created_at FROM Notifications " +
                            "ORDER BY created_at DESC LIMIT 30");
            ResultSet rs = ps.executeQuery();
            boolean any = false;
            while (rs.next()) {
                any = true;
                boolean read = rs.getBoolean("is_read");
                HBox row = new HBox(10);
                row.setPadding(new Insets(12, 16, 12, 16));
                row.setStyle("-fx-border-color:transparent transparent "
                        + ThemeUtil.BORDER + " transparent;-fx-border-width:0 0 1 0;");

                if (!read) {
                    Label dot = new Label("●");
                    dot.setTextFill(Color.web(ThemeUtil.BLUE));
                    dot.setFont(Font.font(8));
                    row.getChildren().add(dot);
                }
                Label msg = new Label(rs.getString("message"));
                msg.setTextFill(Color.web(read ? ThemeUtil.TEXT_MUTED : ThemeUtil.TEXT_PRIMARY));
                msg.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
                msg.setWrapText(true);
                msg.setMaxWidth(300);
                row.getChildren().add(msg);
                listBox.getChildren().add(row);
            }
            if (!any) {
                Label empty = new Label("No notifications yet.");
                empty.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
                empty.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
                empty.setPadding(new Insets(20, 16, 20, 16));
                listBox.getChildren().add(empty);
            }

            // Mark all as read
            con.createStatement().executeUpdate(
                    "UPDATE Notifications SET is_read=1 WHERE is_read=0");

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        ScrollPane sp = new ScrollPane(listBox);
        sp.setFitToWidth(true);
        sp.setFitToHeight(false);

        sp.setStyle("-fx-background-color:" + ThemeUtil.BG_CARD + ";-fx-background:transparent;");

        Scene scene = new Scene(sp, 380, 460);
        try {
            var css = getClass().getResource("/style/style.css");
            if (css != null)
                scene.getStylesheets().add(css.toExternalForm());
        } catch (Exception ignored) {
        }
        popup.setScene(scene);
        popup.show();

        // Reset bell badge after opening
        notifBtn.setText("🔔");
    }

    // ── KPI row ────────────────────────────────────────────────────
    private HBox buildKpiRow() {
        int totalBooks = safeQuery("SELECT COUNT(*) FROM Books");
        int members = safeQuery("SELECT COUNT(*) FROM Members WHERE is_blocked=0");
        int issued = safeQuery("SELECT COUNT(*) FROM IssueBook WHERE status='ISSUED'");
        int overdue = safeQuery(
                "SELECT COUNT(*) FROM IssueBook WHERE status='ISSUED' AND due_date < CURDATE()");
        int revenue = safeQuery("SELECT COALESCE(SUM(amount_paid),0) FROM Payments");

        VBox c1 = ThemeUtil.kpiCard("Total Books", String.valueOf(totalBooks), ThemeUtil.BLUE);
        VBox c2 = ThemeUtil.kpiCard("Active Members", String.valueOf(members), ThemeUtil.GREEN);
        VBox c3 = ThemeUtil.kpiCard("Books Issued", String.valueOf(issued), ThemeUtil.AMBER);
        VBox c4 = ThemeUtil.kpiCard("Overdue", String.valueOf(overdue), ThemeUtil.RED);
        VBox c5 = ThemeUtil.kpiCard("Revenue ₹", String.valueOf(revenue), ThemeUtil.GOLD);

        HBox row = new HBox(14, c1, c2, c3, c4, c5);
        for (var c : List.of(c1, c2, c3, c4, c5))
            HBox.setHgrow(c, Priority.ALWAYS);
        return row;
    }

    // ── Charts row ─────────────────────────────────────────────────
    private HBox buildChartsRow() {
        VBox issueChart = buildBarChart();
        VBox genreChart = buildPieChart();
        HBox row = new HBox(16, issueChart, genreChart);
        HBox.setHgrow(issueChart, Priority.ALWAYS);
        HBox.setHgrow(genreChart, Priority.ALWAYS);
        return row;
    }

    private VBox buildBarChart() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle(ThemeUtil.cardStyle());

        Label title = new Label("Issues — Last 7 Days");
        title.setFont(Font.font(ThemeUtil.FONT_BODY, FontWeight.MEDIUM, 13.5));
        title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setTickLabelFill(Color.web(ThemeUtil.TEXT_MUTED));
        yAxis.setTickLabelFill(Color.web(ThemeUtil.TEXT_MUTED));

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setBarGap(4);
        chart.setCategoryGap(14);
        chart.setPrefHeight(210);
        chart.setStyle("-fx-background-color:transparent;-fx-plot-background-color:transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        LocalDate today = LocalDate.now();
        try (Connection con = DBConnection.getConnection()) {
            for (int i = 6; i >= 0; i--) {
                LocalDate d = today.minusDays(i);
                PreparedStatement ps = con.prepareStatement(
                        "SELECT COUNT(*) FROM IssueBook WHERE issue_date = ?");
                ps.setDate(1, Date.valueOf(d));
                ResultSet rs = ps.executeQuery();
                int count = rs.next() ? rs.getInt(1) : 0;
                String day = d.getDayOfWeek()
                        .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                series.getData().add(new XYChart.Data<>(day, count));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        chart.getData().add(series);
        Platform.runLater(() -> {
            for (XYChart.Data<String, Number> item : series.getData()) {
                if (item.getNode() != null)
                    item.getNode().setStyle("-fx-bar-fill:linear-gradient(to top,"
                            + ThemeUtil.GOLD + "," + ThemeUtil.GOLD_LIGHT + ");");
            }
        });

        card.getChildren().addAll(title, chart);
        return card;
    }

    private VBox buildPieChart() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle(ThemeUtil.cardStyle());

        Label title = new Label("Books by Genre");
        title.setFont(Font.font(ThemeUtil.FONT_BODY, FontWeight.MEDIUM, 13.5));
        title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        PieChart pie = new PieChart();
        pie.setLegendVisible(true);
        pie.setAnimated(false);
        pie.setPrefHeight(210);
        pie.setStyle("-fx-background-color:transparent;");

        String[] colors = {
                ThemeUtil.BLUE, ThemeUtil.GREEN, ThemeUtil.AMBER,
                ThemeUtil.RED, ThemeUtil.PURPLE, ThemeUtil.GOLD
        };

        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                    "SELECT genre, COUNT(*) c FROM Books GROUP BY genre ORDER BY c DESC LIMIT 6");
            int ci = 0;
            while (rs.next()) {
                PieChart.Data slice = new PieChart.Data(
                        rs.getString(1) + " (" + rs.getInt(2) + ")", rs.getInt(2));
                pie.getData().add(slice);
                final String col = colors[ci++ % colors.length];
                Platform.runLater(() -> {
                    if (slice.getNode() != null)
                        slice.getNode().setStyle("-fx-pie-color:" + col + ";");
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            pie.getData().add(new PieChart.Data("No data", 1));
        }

        card.getChildren().addAll(title, pie);
        return card;
    }

    // ── Recent activity table ──────────────────────────────────────
    private VBox buildRecentTable() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setStyle(ThemeUtil.cardStyle());

        Label title = new Label("Recent Activity");
        title.setFont(Font.font(ThemeUtil.FONT_BODY, FontWeight.MEDIUM, 14));
        title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        TableView<String[]> table = new TableView<>();
        table.setStyle(ThemeUtil.tableStyle());
        table.setPrefHeight(220);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        String[] cols = { "Member", "Book", "Issue Date", "Due Date", "Status" };
        for (int i = 0; i < cols.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[idx]));
            if (i == 4) {
                col.setCellFactory(tc -> new TableCell<>() {
                    @Override
                    protected void updateItem(String s, boolean empty) {
                        super.updateItem(s, empty);
                        if (empty || s == null) {
                            setGraphic(null);
                            return;
                        }
                        setGraphic("ISSUED".equals(s) ? ThemeUtil.badgeInfo(s)
                                : "RETURNED".equals(s) ? ThemeUtil.badgeSuccess(s)
                                        : "LOST".equals(s) ? ThemeUtil.badgeDanger(s)
                                                : ThemeUtil.badgeWarning(s));
                    }
                });
            }
            table.getColumns().add(col);
        }

        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                    "SELECT m.member_name, b.title, ib.issue_date, ib.due_date, ib.status " +
                            "FROM IssueBook ib " +
                            "JOIN Members m ON ib.member_id = m.member_id " +
                            "JOIN Books   b ON ib.book_id   = b.book_id " +
                            "ORDER BY ib.issue_date DESC LIMIT 10");
            while (rs.next()) {
                table.getItems().add(new String[] {
                        rs.getString(1), rs.getString(2),
                        String.valueOf(rs.getDate(3)),
                        String.valueOf(rs.getDate(4)),
                        rs.getString(5)
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (table.getItems().isEmpty())
            table.setPlaceholder(new Label("No activity yet."));

        card.getChildren().addAll(title, ThemeUtil.hSep(), table);
        return card;
    }

    // ── Quick actions ──────────────────────────────────────────────
    private HBox buildQuickActions(Stage stage) {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setStyle(ThemeUtil.cardStyle());
        HBox.setHgrow(card, Priority.ALWAYS);

        Label title = new Label("Quick Actions");
        title.setFont(Font.font(ThemeUtil.FONT_BODY, FontWeight.MEDIUM, 14));
        title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        Button btnBooks = quickBtn("Books", ThemeUtil.btnInfo());
        Button btnMembers = quickBtn("Members", ThemeUtil.btnSuccess());
        Button btnIssue = quickBtn("Issue / Return", ThemeUtil.btnPrimary());
        Button btnPayments = quickBtn("Payments", ThemeUtil.btnSecondary());

        btnBooks.setOnAction(e -> new BooksController().showBooksPage(stage));
        btnMembers.setOnAction(e -> new MembersController().showMembersPage(stage));
        btnIssue.setOnAction(e -> new IssueController().showIssuePage(stage));
        btnPayments.setOnAction(e -> new PaymentController().showPaymentPage(stage));

        HBox btnRow = new HBox(12, btnBooks, btnMembers, btnIssue, btnPayments);
        card.getChildren().addAll(title, btnRow);
        return new HBox(card);
    }

    // ── Helpers ────────────────────────────────────────────────────
    private Button quickBtn(String label, String style) {
        Button btn = new Button(label);
        btn.setStyle(style + "-fx-padding:11 20 11 20;");
        btn.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
        ThemeUtil.hoverScale(btn);
        return btn;
    }

    private int safeQuery(String sql) {
        try (Connection con = DBConnection.getConnection();
                ResultSet rs = con.createStatement().executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            System.err.println("[Dashboard] Query failed: " + sql + " → " + e.getMessage());
            return 0;
        }
    }
}
