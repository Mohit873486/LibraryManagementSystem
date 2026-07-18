package controller;

import db.DBConnection;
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
import model.Member;
import util.SidebarFactory;
import util.ThemeUtil;

import java.sql.*;

public class MembersController {

  private TableView<Member> table = new TableView<>();
  private Label msgLabel = new Label();

  public void showMembersPage(Stage stage) {
    stage.setTitle("LibraryOS — Members");
    stage.setMaximized(true);

    BorderPane root = ThemeUtil.pageRoot();
    root.setLeft(SidebarFactory.createSidebar(stage, "members"));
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
    Label title = new Label("Members");
    title.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 28));
    title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));
    Label sub = new Label("Add, update and manage library members");
    sub.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
    sub.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
    VBox header = new VBox(4, title, sub);

    // ── Form card ──────────────────────────────────────────────
    TextField txtId = new TextField();
    txtId.setDisable(true);
    TextField txtName = field("Full Name");
    TextField txtEmail = field("Email");
    TextField txtMobile = field("Mobile Number");

    Button addBtn = new Button("Add Member");
    Button updateBtn = new Button("Update");
    Button deleteBtn = new Button("Delete");
    addBtn.setStyle(ThemeUtil.btnSuccess());
    updateBtn.setStyle(ThemeUtil.btnPrimary());
    deleteBtn.setStyle(ThemeUtil.btnDanger());
    ThemeUtil.hoverScale(addBtn);
    ThemeUtil.hoverScale(updateBtn);
    ThemeUtil.hoverScale(deleteBtn);
    updateBtn.setDisable(true);
    deleteBtn.setDisable(true);

    HBox fields = new HBox(12,
        withLabel("Name", txtName),
        withLabel("Email", txtEmail),
        withLabel("Mobile", txtMobile));
    for (var n : fields.getChildren())
      HBox.setHgrow(n, Priority.ALWAYS);
    HBox btnRow = new HBox(10, addBtn, updateBtn, deleteBtn);

    VBox formCard = new VBox(14, fields, btnRow);
    formCard.setPadding(new Insets(22));
    formCard.setStyle(ThemeUtil.cardStyle());

    // ── Table ──────────────────────────────────────────────────
    buildTable();
    loadMembers();

    table.setOnMouseClicked(e -> {
      Member m = table.getSelectionModel().getSelectedItem();
      if (m != null) {
        txtId.setText(String.valueOf(m.getId()));
        txtName.setText(m.getName());
        txtEmail.setText(m.getEmail());
        txtMobile.setText(m.getMobile());
        updateBtn.setDisable(false);
        deleteBtn.setDisable(false);
      }
    });

    msgLabel.setWrapText(true);
    msgLabel.setMaxWidth(Double.MAX_VALUE);

    // ── Add ────────────────────────────────────────────────────
    addBtn.setOnAction(e -> {
      if (txtName.getText().isEmpty() || txtEmail.getText().isEmpty()) {
        ThemeUtil.showMsg(msgLabel, "Name and email are required.", true);
        return;
      }
      try (Connection con = DBConnection.getConnection()) {
        PreparedStatement chk = con.prepareStatement(
            "SELECT 1 FROM Members WHERE email = ?");
        chk.setString(1, txtEmail.getText().trim());
        if (chk.executeQuery().next()) {
          ThemeUtil.showMsg(msgLabel, "A member with this email already exists.", true);
          return;
        }
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO Members(member_name, email, mobile_number) VALUES(?,?,?)");
        ps.setString(1, txtName.getText().trim());
        ps.setString(2, txtEmail.getText().trim());
        ps.setString(3, txtMobile.getText().trim());
        ps.executeUpdate();
        ThemeUtil.showMsg(msgLabel, "Member added successfully.", false);
        loadMembers();
        txtName.clear();
        txtEmail.clear();
        txtMobile.clear();
      } catch (Exception ex) {
        ThemeUtil.showMsg(msgLabel, "Error: " + ex.getMessage(), true);
        ex.printStackTrace();
      }
    });

    // ── Update ─────────────────────────────────────────────────
    updateBtn.setOnAction(e -> {
      if (txtId.getText().isEmpty()) {
        ThemeUtil.showMsg(msgLabel, "Select a member first.", true);
        return;
      }
      try (Connection con = DBConnection.getConnection()) {
        PreparedStatement ps = con.prepareStatement(
            "UPDATE Members SET member_name=?, email=?, mobile_number=? WHERE member_id=?");
        ps.setString(1, txtName.getText().trim());
        ps.setString(2, txtEmail.getText().trim());
        ps.setString(3, txtMobile.getText().trim());
        ps.setInt(4, Integer.parseInt(txtId.getText()));
        ps.executeUpdate();
        ThemeUtil.showMsg(msgLabel, "Member updated.", false);
        loadMembers();
      } catch (Exception ex) {
        ThemeUtil.showMsg(msgLabel, "Update failed: " + ex.getMessage(), true);
        ex.printStackTrace();
      }
    });

    // ── Delete ─────────────────────────────────────────────────
    deleteBtn.setOnAction(e -> {
      if (txtId.getText().isEmpty()) {
        ThemeUtil.showMsg(msgLabel, "Select a member first.", true);
        return;
      }
      Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
      confirm.setTitle("Delete Member");
      confirm.setHeaderText(null);
      confirm.setContentText("Delete \"" + txtName.getText() + "\"? This cannot be undone.");
      confirm.showAndWait().ifPresent(btn -> {
        if (btn != ButtonType.OK)
          return;
        try (Connection con = DBConnection.getConnection()) {
          PreparedStatement ps = con.prepareStatement(
              "DELETE FROM Members WHERE member_id=?");
          ps.setInt(1, Integer.parseInt(txtId.getText()));
          ps.executeUpdate();
          ThemeUtil.showMsg(msgLabel, "Member deleted.", false);
          loadMembers();
          txtId.clear();
          txtName.clear();
          txtEmail.clear();
          txtMobile.clear();
          updateBtn.setDisable(true);
          deleteBtn.setDisable(true);
        } catch (Exception ex) {
          ThemeUtil.showMsg(msgLabel, "Cannot delete — member may have active issues.", true);
        }
      });
    });

    content.getChildren().addAll(header, formCard, msgLabel, table);
    ThemeUtil.staggerChildren(content, 40);

    ScrollPane scroll = new ScrollPane(content);
    scroll.setFitToWidth(true);
    scroll.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";-fx-background:transparent;");
    return scroll;
  }

  private void buildTable() {
    table.setStyle(ThemeUtil.tableStyle());
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    table.setPrefHeight(450);

    String[] cols = { "ID", "Name", "Email", "Mobile", "Role", "Wallet ₹", "Points", "Status" };
    for (int i = 0; i < cols.length; i++) {
      final int idx = i;
      TableColumn<Member, String> col = new TableColumn<>(cols[i]);
      col.setCellValueFactory(d -> new SimpleStringProperty(switch (idx) {
        case 0 -> String.valueOf(d.getValue().getId());
        case 1 -> d.getValue().getName();
        case 2 -> d.getValue().getEmail();
        case 3 -> d.getValue().getMobile();
        case 4 -> d.getValue().getRole();
        case 5 -> "₹" + d.getValue().getWallet();
        case 6 -> String.valueOf(d.getValue().getPoints());
        case 7 -> d.getValue().isBlocked() ? "Blocked" : "Active";
        default -> "";
      }));
      if (i == 7) {
        col.setCellFactory(tc -> new TableCell<>() {
          @Override
          protected void updateItem(String s, boolean empty) {
            super.updateItem(s, empty);
            if (empty || s == null) {
              setGraphic(null);
              return;
            }
            setGraphic("Blocked".equals(s)
                ? ThemeUtil.badgeDanger(s)
                : ThemeUtil.badgeSuccess(s));
          }
        });
      }
      table.getColumns().add(col);
    }
  }

  private void loadMembers() {
    table.getItems().clear();
    try (Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "SELECT member_id, member_name, email, mobile_number, " +
                "role, wallet_balance, points, is_blocked FROM Members ORDER BY member_name");
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        // Uses the full 8-arg constructor defined in Member.java
        table.getItems().add(new Member(
            rs.getInt("member_id"),
            rs.getString("member_name"),
            rs.getString("email"),
            rs.getString("mobile_number"),
            rs.getString("role"),
            rs.getDouble("wallet_balance"),
            rs.getInt("points"),
            rs.getBoolean("is_blocked")));
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  // ── UI Helpers ─────────────────────────────────────────────────
  private VBox withLabel(String lbl, TextField tf) {
    Label l = new Label(lbl.toUpperCase());
    l.setFont(Font.font(ThemeUtil.FONT_BODY, 10));
    l.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
    VBox box = new VBox(5, l, tf);
    HBox.setHgrow(box, Priority.ALWAYS);
    return box;
  }

  private TextField field(String prompt) {
    TextField tf = new TextField();
    tf.setPromptText(prompt);
    tf.setMaxWidth(Double.MAX_VALUE);
    ThemeUtil.styleInput(tf);
    return tf;
  }
}
