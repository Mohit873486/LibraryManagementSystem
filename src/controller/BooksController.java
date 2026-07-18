package controller;

import db.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import model.Book;
import util.SidebarFactory;
import util.*;
import java.sql.*;

public class BooksController {

    private TableView<Book> table = new TableView<>();
    private Label msgLabel = new Label();

    public void showBooksPage(Stage stage) {
        stage.setTitle("LibraryOS — Books");
        stage.setMaximized(true);

        BorderPane root = ThemeUtil.pageRoot();
        root.setLeft(SidebarFactory.createSidebar(stage, "books"));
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
        Label title = new Label("Book Inventory");
        title.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 28));
        title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));
        Label sub = new Label("Manage, search and update the book collection");
        sub.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
        sub.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        VBox header = new VBox(4, title, sub);

        // ── Search + Add row ───────────────────────────────────────
        TextField search = new TextField();
        search.setPromptText("Search by title, author or genre…");
        search.setPrefWidth(340);
        ThemeUtil.styleInput(search);

        Button addNewBtn = new Button("+ Add New Book");
        addNewBtn.setStyle(ThemeUtil.btnPrimary());
        ThemeUtil.hoverScale(addNewBtn);

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        HBox topRow = new HBox(12, search, sp, addNewBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // ── Form card ──────────────────────────────────────────────
        VBox formCard = buildFormCard();

        // ── Table ──────────────────────────────────────────────────
        buildTable();
        loadBooks();

        // ── Search logic ───────────────────────────────────────────
        search.textProperty().addListener((obs, ov, nv) -> {
            if (nv.isEmpty()) loadBooks(); else filterBooks(nv);
        });

        addNewBtn.setOnAction(e -> {
            formCard.setVisible(!formCard.isVisible());
            formCard.setManaged(!formCard.isManaged());
        });

        msgLabel.setWrapText(true);
        msgLabel.setMaxWidth(Double.MAX_VALUE);

        content.getChildren().addAll(header, topRow, formCard, msgLabel, table);
        ThemeUtil.staggerChildren(content, 40);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";-fx-background:transparent;");
        return scroll;
    }

    // ── Form ───────────────────────────────────────────────────────
    private TextField txtId, txtTitle, txtAuthor, txtGenre, txtCopies, txtPrice;
    private Button btnUpdate, btnDelete;

    private VBox buildFormCard() {
        txtId     = new TextField(); txtId.setDisable(true);
        txtTitle  = field("Title");
        txtAuthor = field("Author");
        txtGenre  = field("Genre");
        txtCopies = field("Available Copies");
        txtPrice  = field("Price (₹)");

        btnUpdate = new Button("✏ Update");
        btnDelete = new Button("🗑 Delete");
        Button btnAdd = new Button("➕ Add Book");

        btnAdd.setStyle(ThemeUtil.btnSuccess());
        btnUpdate.setStyle(ThemeUtil.btnPrimary());
        btnDelete.setStyle(ThemeUtil.btnDanger());

        ThemeUtil.hoverScale(btnAdd);
        ThemeUtil.hoverScale(btnUpdate);
        ThemeUtil.hoverScale(btnDelete);

        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);

        HBox fields1 = new HBox(12, withLabel("Title", txtTitle), withLabel("Author", txtAuthor));
        HBox fields2 = new HBox(12, withLabel("Genre", txtGenre), withLabel("Copies", txtCopies), withLabel("Price ₹", txtPrice));
        for (var n : fields1.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        for (var n : fields2.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        HBox btnRow = new HBox(10, btnAdd, btnUpdate, btnDelete);

        btnAdd.setOnAction(e -> addBook());
        btnUpdate.setOnAction(e -> updateBook());
        btnDelete.setOnAction(e -> deleteBook());

        VBox card = new VBox(14, fields1, fields2, btnRow);
        card.setPadding(new Insets(22));
        card.setStyle(ThemeUtil.cardStyle());
        card.setVisible(false);
        card.setManaged(false);
        return card;
    }

    private void buildTable() {
        table.setStyle(ThemeUtil.tableStyle());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(450);

        String[] cols = { "ID", "Title", "Author", "Genre", "Copies", "Price ₹" };
        for (int i = 0; i < cols.length; i++) {
            final int idx = i;
            TableColumn<Book, String> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(switch(idx) {
                case 0 -> String.valueOf(d.getValue().getId());
                case 1 -> d.getValue().getTitle();
                case 2 -> d.getValue().getAuthor();
                case 3 -> d.getValue().getGenre();
                case 4 -> String.valueOf(d.getValue().getCopies());
                case 5 -> "₹" + d.getValue().getPrice();
                default -> "";
            }));
            if (i == 4) { // Copies — color code
                col.setCellFactory(tc -> new TableCell<>() {
                    @Override protected void updateItem(String s, boolean empty) {
                        super.updateItem(s, empty);
                        if (empty || s == null) { setText(null); return; }
                        setText(s);
                        int v = Integer.parseInt(s);
                        setTextFill(v == 0 ? Color.web(ThemeUtil.RED) :
                                    v <= 2 ? Color.web(ThemeUtil.AMBER) :
                                             Color.web(ThemeUtil.GREEN));
                    }
                });
            }
            table.getColumns().add(col);
        }

        table.setOnMouseClicked(e -> {
            Book b = table.getSelectionModel().getSelectedItem();
            if (b != null) {
                txtId.setText(String.valueOf(b.getId()));
                txtTitle.setText(b.getTitle());
                txtAuthor.setText(b.getAuthor());
                txtGenre.setText(b.getGenre());
                txtCopies.setText(String.valueOf(b.getCopies()));
                txtPrice.setText(String.valueOf(b.getPrice()));
                btnUpdate.setDisable(false);
                btnDelete.setDisable(false);
            }
        });
    }

    // ── CRUD ───────────────────────────────────────────────────────
    private void addBook() {
        if (txtTitle.getText().isEmpty() || txtAuthor.getText().isEmpty()) {
            ThemeUtil.showMsg(msgLabel, "Title and Author are required.", true); return;
        }
        try (Connection con = DBConnection.getConnection()) {
            int copies = safeInt(txtCopies.getText(), 1);
            double price = safeDouble(txtPrice.getText(), 0.0);
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Books(title,author,genre,available_copies,price) VALUES(?,?,?,?,?)");
            ps.setString(1, txtTitle.getText().trim());
            ps.setString(2, txtAuthor.getText().trim());
            ps.setString(3, txtGenre.getText().trim());
            ps.setInt(4, copies);
            ps.setDouble(5, price);
            ps.executeUpdate();
            ThemeUtil.showMsg(msgLabel, "Book \"" + txtTitle.getText() + "\" added successfully.", false);
            loadBooks(); clearForm();
        } catch (SQLIntegrityConstraintViolationException ex) {
            ThemeUtil.showMsg(msgLabel, "A book with this title and author already exists.", true);
        } catch (Exception ex) {
            ThemeUtil.showMsg(msgLabel, "Error adding book: " + ex.getMessage(), true);
            ex.printStackTrace();
        }
    }

    private void updateBook() {
        if (txtId.getText().isEmpty()) { ThemeUtil.showMsg(msgLabel, "Select a book first.", true); return; }
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE Books SET title=?,author=?,genre=?,available_copies=?,price=? WHERE book_id=?");
            ps.setString(1, txtTitle.getText());
            ps.setString(2, txtAuthor.getText());
            ps.setString(3, txtGenre.getText());
            ps.setInt(4, safeInt(txtCopies.getText(), 1));
            ps.setDouble(5, safeDouble(txtPrice.getText(), 0));
            ps.setInt(6, Integer.parseInt(txtId.getText()));
            ps.executeUpdate();
            ThemeUtil.showMsg(msgLabel, "Book updated successfully.", false);
            loadBooks();
        } catch (Exception ex) {
            ThemeUtil.showMsg(msgLabel, "Update failed: " + ex.getMessage(), true);
            ex.printStackTrace();
        }
    }

    private void deleteBook() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Book");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete \"" + txtTitle.getText() + "\"? This cannot be undone.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.OK) return;
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement("DELETE FROM Books WHERE book_id=?");
                ps.setInt(1, Integer.parseInt(txtId.getText()));
                ps.executeUpdate();
                ThemeUtil.showMsg(msgLabel, "Book deleted.", false);
                loadBooks(); clearForm();
            } catch (Exception ex) {
                ThemeUtil.showMsg(msgLabel, "Cannot delete — book may have active issue records.", true);
            }
        });
    }

    private void loadBooks() {
        table.getItems().clear();
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM Books ORDER BY title");
            while (rs.next()) table.getItems().add(new Book(
                rs.getInt("book_id"), rs.getString("title"), rs.getString("author"),
                rs.getString("genre"), rs.getInt("available_copies"), rs.getDouble("price")));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void filterBooks(String kw) {
        table.getItems().clear();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM Books WHERE title LIKE ? OR author LIKE ? OR genre LIKE ? ORDER BY title");
            String q = "%" + kw + "%";
            ps.setString(1, q); ps.setString(2, q); ps.setString(3, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) table.getItems().add(new Book(
                rs.getInt("book_id"), rs.getString("title"), rs.getString("author"),
                rs.getString("genre"), rs.getInt("available_copies"), rs.getDouble("price")));
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Helpers ────────────────────────────────────────────────────
    private VBox withLabel(String lbl, TextField tf) {
        Label l = new Label(lbl.toUpperCase());
        l.setFont(Font.font(ThemeUtil.FONT_BODY, 10));
        l.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        l.setStyle("-fx-letter-spacing:0.8px;");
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

    private void clearForm() {
        txtId.clear(); txtTitle.clear(); txtAuthor.clear();
        txtGenre.clear(); txtCopies.clear(); txtPrice.clear();
        btnUpdate.setDisable(true); btnDelete.setDisable(true);
    }

    private int safeInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }
    private double safeDouble(String s, double def) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; }
    }
}