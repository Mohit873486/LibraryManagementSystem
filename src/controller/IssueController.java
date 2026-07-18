package controller;

import javafx.animation.FadeTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import util.SidebarFactory;
import util.ThemeUtil;

import java.sql.*;
import java.time.LocalDate;

import db.DBConnection;

public class IssueController {

  public void showIssuePage(Stage stage) {
    stage.setTitle("LibraryOS — Issue / Return");
    stage.setMaximized(true);

    BorderPane root = ThemeUtil.pageRoot();
    root.setLeft(SidebarFactory.createSidebar(stage, "issue"));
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

    Label title = new Label("Issue / Return Book");
    title.setFont(Font.font(ThemeUtil.FONT_DISPLAY, javafx.scene.text.FontWeight.BOLD, 28));
    title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));
    Label sub = new Label("Issue books to members and process returns");
    sub.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
    sub.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
    VBox header = new VBox(4, title, sub);

    // ── Form card ──────────────────────────────────────────────
    ComboBox<String> memberBox = new ComboBox<>();
    ComboBox<String> bookBox = new ComboBox<>();
    memberBox.setPromptText("Select Member");
    bookBox.setPromptText("Select Book");
    memberBox.setPrefWidth(280);
    bookBox.setPrefWidth(280);
    ThemeUtil.styleCombo(memberBox);
    ThemeUtil.styleCombo(bookBox);
    loadMembers(memberBox);
    loadBooks(bookBox);

    DatePicker issueDate = new DatePicker(LocalDate.now());
    DatePicker dueDate = new DatePicker(LocalDate.now().plusDays(7));

    Label msg = new Label();
    msg.setWrapText(true);
    msg.setMaxWidth(Double.MAX_VALUE);

    Button btnIssue = new Button("Issue Book");
    Button btnReturn = new Button("Return Selected");
    btnIssue.setStyle(ThemeUtil.btnSuccess());
    btnReturn.setStyle(ThemeUtil.btnPrimary());
    ThemeUtil.hoverScale(btnIssue);
    ThemeUtil.hoverScale(btnReturn);

    HBox memberRow = new HBox(12, labeled("Member", memberBox), labeled("Book", bookBox));
    HBox dateRow = new HBox(12, labeled("Issue Date", issueDate), labeled("Due Date", dueDate));
    HBox btnRow = new HBox(12, btnIssue, btnReturn);

    VBox formCard = new VBox(14, memberRow, dateRow, btnRow);
    formCard.setPadding(new Insets(22));
    formCard.setStyle(ThemeUtil.cardStyle());

    // ── Table ──────────────────────────────────────────────────
    TableView<String[]> table = new TableView<>();
    table.setStyle(ThemeUtil.tableStyle());
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    table.setPrefHeight(400);

    String[] cols = { "Member", "Book", "Issue Date", "Return Date", "Status" };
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
            setGraphic("ISSUED".equals(s) ? ThemeUtil.badgeInfo(s)
                : "RETURNED".equals(s) ? ThemeUtil.badgeSuccess(s)
                    : ThemeUtil.badgeDanger(s));
          }
        });
      }
      table.getColumns().add(col);
    }
    loadIssueRecords(table);

    content.getChildren().addAll(header, formCard, msg, table);
    ThemeUtil.staggerChildren(content, 40);

    // ── Issue action ───────────────────────────────────────────
    btnIssue.setOnAction(e -> {
      btnIssue.setDisable(true);
      if (memberBox.getValue() == null || bookBox.getValue() == null) {
        ThemeUtil.showMsg(msg, "Please select both a member and a book.", true);
        btnIssue.setDisable(false);
        return;
      }
      try (Connection con = DBConnection.getConnection()) {
        int memberId = Integer.parseInt(memberBox.getValue().split("-")[0].trim());
        int bookId = Integer.parseInt(bookBox.getValue().split("-")[0].trim());

        // Check available copies
        PreparedStatement chkCopies = con.prepareStatement(
            "SELECT available_copies FROM Books WHERE book_id = ?");
        chkCopies.setInt(1, bookId);
        ResultSet rsCopies = chkCopies.executeQuery();
        if (rsCopies.next() && rsCopies.getInt(1) <= 0) {
          ThemeUtil.showMsg(msg, "No copies available for this book.", true);
          btnIssue.setDisable(false);
          return;
        }

        // Check already issued
        PreparedStatement chkIssued = con.prepareStatement(
            "SELECT 1 FROM IssueBook WHERE book_id=? AND member_id=? AND status='ISSUED'");
        chkIssued.setInt(1, bookId);
        chkIssued.setInt(2, memberId);
        if (chkIssued.executeQuery().next()) {
          ThemeUtil.showMsg(msg, "This member already has this book issued.", true);
          btnIssue.setDisable(false);
          return;
        }

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO IssueBook(book_id, member_id, issue_date, due_date, status) " +
                "VALUES (?, ?, ?, ?, 'ISSUED')");
        ps.setInt(1, bookId);
        ps.setInt(2, memberId);
        ps.setDate(3, Date.valueOf(issueDate.getValue()));
        ps.setDate(4, Date.valueOf(dueDate.getValue()));
        ps.executeUpdate();

        ThemeUtil.showMsg(msg, "Book issued successfully.", false);
        loadIssueRecords(table);
        loadBooks(bookBox); // refresh available count in dropdown

      } catch (SQLIntegrityConstraintViolationException ex) {
        ThemeUtil.showMsg(msg, "Issue blocked by database rule: " + ex.getMessage(), true);
      } catch (Exception ex) {
        ThemeUtil.showMsg(msg, "Issue failed: " + ex.getMessage(), true);
        ex.printStackTrace();
      }
      btnIssue.setDisable(false);
    });

    // ── Return action (FIXED) ──────────────────────────────────
    btnReturn.setOnAction(e -> {
      String[] row = table.getSelectionModel().getSelectedItem();
      if (row == null) {
        ThemeUtil.showMsg(msg, "Select a row in the table to return.", true);
        return;
      }

      // row[0] = "memberId-memberName", row[1] = "bookId-bookTitle"
      int memberId = Integer.parseInt(row[0].split("-")[0].trim());
      int bookId = Integer.parseInt(row[1].split("-")[0].trim());

      if (!"ISSUED".equals(row[4])) {
        ThemeUtil.showMsg(msg, "This record is already returned or lost.", true);
        return;
      }

      try (Connection con = DBConnection.getConnection()) {
        // Setting return_date fires trg_fine_calculation (BEFORE UPDATE)
        // which sets status=RETURNED, calculates fine, due_amount.
        // Then trg_after_return_actions (AFTER UPDATE) restores copies,
        // refunds wallet, awards points. Do NOT duplicate any of that here.
        PreparedStatement ps = con.prepareStatement(
            "UPDATE IssueBook SET return_date = ? " +
                "WHERE member_id = ? AND book_id = ? AND status = 'ISSUED'");
        ps.setDate(1, Date.valueOf(LocalDate.now()));
        ps.setInt(2, memberId);
        ps.setInt(3, bookId);

        int affected = ps.executeUpdate(); // CRITICAL: check this

        if (affected == 0) {
          ThemeUtil.showMsg(msg,
              "Nothing updated — book may already be returned. Refreshing table.", true);
        } else {
          ThemeUtil.showMsg(msg, "Book returned successfully.", false);
        }
        loadIssueRecords(table);
        loadBooks(bookBox);

      } catch (Exception ex) {
        ThemeUtil.showMsg(msg, "Return failed: " + ex.getMessage(), true);
        ex.printStackTrace();
      }
    });

    ScrollPane scroll = new ScrollPane(content);
    scroll.setFitToWidth(true);
    scroll.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";-fx-background:transparent;");
    return scroll;
  }

  // ── Data loaders ───────────────────────────────────────────────
  private void loadMembers(ComboBox<String> box) {
    box.getItems().clear();
    try (Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "SELECT member_id, member_name FROM Members WHERE is_blocked=0 ORDER BY member_name");
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        box.getItems().add(rs.getInt(1) + " - " + rs.getString(2));
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void loadBooks(ComboBox<String> box) {
    box.getItems().clear();
    try (Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "SELECT book_id, title, available_copies FROM Books ORDER BY title");
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        box.getItems().add(rs.getInt(1) + " - " + rs.getString(2)
            + " (" + rs.getInt(3) + " left)");
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void loadIssueRecords(TableView<String[]> table) {
    table.getItems().clear();
    try (Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "SELECT m.member_id, b.book_id, m.member_name, b.title, " +
                "ib.issue_date, ib.return_date, ib.status " +
                "FROM IssueBook ib " +
                "JOIN Members m ON ib.member_id = m.member_id " +
                "JOIN Books   b ON ib.book_id   = b.book_id " +
                "ORDER BY ib.issue_date DESC");
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        table.getItems().add(new String[] {
            rs.getInt(1) + "-" + rs.getString(3),
            rs.getInt(2) + "-" + rs.getString(4),
            String.valueOf(rs.getDate(5)),
            rs.getDate(6) == null ? "—" : rs.getDate(6).toString(),
            rs.getString(7)
        });
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  // ── UI helper ──────────────────────────────────────────────────
  private VBox labeled(String label, Control ctrl) {
    Label l = new Label(label.toUpperCase());
    l.setFont(Font.font(ThemeUtil.FONT_BODY, 10));
    l.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
    VBox box = new VBox(5, l, ctrl);
    HBox.setHgrow(box, javafx.scene.layout.Priority.ALWAYS);
    return box;
  }
}
