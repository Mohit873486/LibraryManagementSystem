package controller;

import db.DBConnection;
import javafx.animation.ScaleTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import util.SidebarFactory;
import util.ThemeUtil;

import java.sql.*;

public class PaymentController {

  private TableView<String[]> table = new TableView<>();

  public void showPaymentPage(Stage stage) {
    stage.setTitle("LibraryOS — Payments");
    stage.setMaximized(true);

    BorderPane root = ThemeUtil.pageRoot();
    root.setLeft(SidebarFactory.createSidebar(stage, "payment"));
    root.setCenter(buildContent(stage));

    Scene scene = new Scene(root);
    scene.getStylesheets().add(getClass().getResource("/style/style.css").toExternalForm());
    stage.setScene(scene);
    stage.show();
  }

  private ScrollPane buildContent(Stage stage) {
    VBox content = new VBox(24);
    content.setPadding(new Insets(32, 36, 36, 36));
    content.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";");

    // ── Header ─────────────────────────────────────────────────
    Label title = new Label("Payment Dashboard");
    title.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 28));
    title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));
    Label sub = new Label("Track fines, dues and payment history");
    sub.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
    sub.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
    VBox header = new VBox(4, title, sub);

    // ── KPI cards (LIVE data, not hardcoded) ───────────────────
    HBox kpiRow = buildLiveKpiRow();

    // ── Filter panel ───────────────────────────────────────────
    TextField searchField = new TextField();
    searchField.setPromptText("Search member name…");
    ThemeUtil.styleInput(searchField);

    ComboBox<String> filterBox = new ComboBox<>();
    filterBox.getItems().addAll("All", "Paid", "Pending");
    filterBox.setValue("Pending");
    ThemeUtil.styleCombo(filterBox);

    Button refreshBtn = new Button("Refresh");
    refreshBtn.setStyle(ThemeUtil.btnPrimary());
    ThemeUtil.hoverScale(refreshBtn);

    Label filterLbl = lbl("Filter by status");
    Label searchLbl = lbl("Search member");

    VBox filterPanel = new VBox(10,
        searchLbl, searchField,
        filterLbl, filterBox,
        refreshBtn);
    filterPanel.setPadding(new Insets(18));
    filterPanel.setStyle(ThemeUtil.cardStyle());
    filterPanel.setPrefWidth(210);
    filterPanel.setMinWidth(210);

    // ── Table ──────────────────────────────────────────────────
    buildTable();
    loadPayments("Pending", "");

    refreshBtn.setOnAction(e -> {
      loadPayments(filterBox.getValue(), searchField.getText());
    });
    filterBox.setOnAction(e -> loadPayments(filterBox.getValue(), searchField.getText()));
    searchField.textProperty().addListener((o, ov, nv) -> loadPayments(filterBox.getValue(), nv));

    HBox tableRow = new HBox(16, filterPanel, table);
    HBox.setHgrow(table, Priority.ALWAYS);

    content.getChildren().addAll(header, kpiRow, tableRow);
    ThemeUtil.staggerChildren(content, 40);

    ScrollPane scroll = new ScrollPane(content);
    scroll.setFitToWidth(true);
    scroll.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";-fx-background:transparent;");
    return scroll;
  }

  // ── Live KPI row (queries the actual DB) ───────────────────────
  private HBox buildLiveKpiRow() {
    int totalCollected = 0, pending = 0, cleared = 0, membersPaid = 0;
    try (Connection con = DBConnection.getConnection()) {
      ResultSet r1 = con.createStatement().executeQuery(
          "SELECT COALESCE(SUM(amount_paid),0) FROM Payments");
      if (r1.next())
        totalCollected = r1.getInt(1);

      ResultSet r2 = con.createStatement().executeQuery(
          "SELECT COUNT(*) FROM IssueBook WHERE due_amount > 0");
      if (r2.next())
        pending = r2.getInt(1);

      ResultSet r3 = con.createStatement().executeQuery(
          "SELECT COUNT(*) FROM IssueBook WHERE due_amount = 0 AND return_date IS NOT NULL");
      if (r3.next())
        cleared = r3.getInt(1);

      ResultSet r4 = con.createStatement().executeQuery(
          "SELECT COUNT(DISTINCT member_id) FROM Payments");
      if (r4.next())
        membersPaid = r4.getInt(1);
    } catch (Exception e) {
      e.printStackTrace();
    }

    VBox c1 = ThemeUtil.kpiCard("Revenue Collected", "₹" + totalCollected, ThemeUtil.GOLD);
    VBox c2 = ThemeUtil.kpiCard("Pending Dues", String.valueOf(pending), ThemeUtil.RED);
    VBox c3 = ThemeUtil.kpiCard("Cleared", String.valueOf(cleared), ThemeUtil.GREEN);
    VBox c4 = ThemeUtil.kpiCard("Members Paid", String.valueOf(membersPaid), ThemeUtil.BLUE);

    HBox row = new HBox(14, c1, c2, c3, c4);
    for (var c : java.util.List.of(c1, c2, c3, c4))
      HBox.setHgrow(c, Priority.ALWAYS);
    return row;
  }

  // ── Table ──────────────────────────────────────────────────────
  private void buildTable() {
    table.setStyle(ThemeUtil.tableStyle());
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    table.setPrefHeight(450);

    String[] cols = { "Member", "Book", "Fine", "Due", "Status" };
    for (int i = 0; i < cols.length; i++) {
      final int idx = i;
      TableColumn<String[], String> col = new TableColumn<>(cols[i]);
      col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
      if (i == 4) {
        col.setCellFactory(tc -> new TableCell<>() {
          @Override
          protected void updateItem(String s, boolean empty) {
            super.updateItem(s, empty);
            if (empty || s == null) {
              setGraphic(null);
              return;
            }
            setGraphic("Paid".equals(s)
                ? ThemeUtil.badgeSuccess(s)
                : ThemeUtil.badgeWarning(s));
          }
        });
      }
      table.getColumns().add(col);
    }

    // ── Pay action column ──────────────────────────────────────
    TableColumn<String[], String> actionCol = new TableColumn<>("Action");
    actionCol.setCellFactory(col -> new TableCell<>() {
      private final Button btn = new Button("Pay Now");
      {
        btn.setStyle(ThemeUtil.btnSuccess());
        btn.setOnAction(e -> {
          String[] row = getTableView().getItems().get(getIndex());
          if ("Paid".equals(row[4])) {
            showAlert("Already paid", "This due is already cleared.");
            return;
          }
          int memberId = Integer.parseInt(row[5]);
          int bookId = Integer.parseInt(row[6]);

          ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
          st.setFromX(1);
          st.setFromY(1);
          st.setToX(0.9);
          st.setToY(0.9);
          st.setCycleCount(2);
          st.setAutoReverse(true);
          st.play();

          payFine(memberId, bookId);
          showAlert("Payment successful",
              "Member: " + row[0] + "\nBook: " + row[1] + "\nAmount: " + row[3]);

          // Refresh table and KPI
          String filter = ((ComboBox<String>) ((VBox) btn.getScene().lookup(".filter-panel"))
              .getChildren().get(3)).getValue();
          loadPayments(filter, "");
        });
      }

      @Override
      protected void updateItem(String s, boolean empty) {
        super.updateItem(s, empty);
        setGraphic(empty ? null : btn);
      }
    });
    table.getColumns().add(actionCol);
  }

  // ── Load payments ──────────────────────────────────────────────
  private void loadPayments(String filter, String search) {
    table.getItems().clear();
    try (Connection con = DBConnection.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
          "SELECT m.member_name, b.title, " +
              "ib.fine_amount, ib.due_amount, " +
              "CASE WHEN ib.due_amount = 0 THEN 'Paid' ELSE 'Pending' END AS status, " +
              "m.member_id, b.book_id " +
              "FROM IssueBook ib " +
              "JOIN Members m ON ib.member_id = m.member_id " +
              "JOIN Books   b ON ib.book_id   = b.book_id " +
              "ORDER BY ib.issue_date DESC");
      ResultSet rs = ps.executeQuery();
      while (rs.next()) {
        String status = rs.getString(5);
        if (!"All".equals(filter) && !status.equals(filter))
          continue;
        String member = rs.getString(1);
        if (search != null && !search.isEmpty()
            && !member.toLowerCase().contains(search.toLowerCase()))
          continue;
        table.getItems().add(new String[] {
            member,
            rs.getString(2),
            "₹" + rs.getDouble(3),
            "₹" + rs.getDouble(4),
            status,
            String.valueOf(rs.getInt(6)),
            String.valueOf(rs.getInt(7))
        });
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  // ── Pay fine ───────────────────────────────────────────────────
  private void payFine(int memberId, int bookId) {
    try (Connection con = DBConnection.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
          "SELECT issue_id, due_amount FROM IssueBook " +
              "WHERE member_id=? AND book_id=? AND due_amount > 0 LIMIT 1");
      ps.setInt(1, memberId);
      ps.setInt(2, bookId);
      ResultSet rs = ps.executeQuery();
      if (!rs.next()) {
        showAlert("Info", "No due found for this record.");
        return;
      }

      int issueId = rs.getInt("issue_id");
      double amount = rs.getDouble("due_amount");

      PreparedStatement ins = con.prepareStatement(
          "INSERT INTO Payments(member_id, issue_id, amount_paid) VALUES(?,?,?)");
      ins.setInt(1, memberId);
      ins.setInt(2, issueId);
      ins.setDouble(3, amount);
      ins.executeUpdate();
      // trg_after_payment handles unblocking the member automatically
    } catch (Exception e) {
      e.printStackTrace();
      showAlert("Error", "Payment failed: " + e.getMessage());
    }
  }

  // ── Helpers ────────────────────────────────────────────────────
  private Label lbl(String text) {
    Label l = new Label(text.toUpperCase());
    l.setFont(Font.font(ThemeUtil.FONT_BODY, 10));
    l.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
    return l;
  }

  private void showAlert(String title, String msg) {
    Alert a = new Alert(Alert.AlertType.INFORMATION);
    a.setTitle(title);
    a.setHeaderText(null);
    a.setContentText(msg);
    a.show();
  }
}
