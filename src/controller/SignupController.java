package controller;

import db.DBConnection;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import util.PasswordUtil;
import util.ThemeUtil;

import java.sql.*;

public class SignupController {

    public void show(Stage stage) {
        stage.setTitle("LibraryOS — Create Account");
        stage.setWidth(500);
        stage.setHeight(640);
        stage.setResizable(false);
        stage.centerOnScreen();

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";");
        root.setPadding(new Insets(0, 56, 0, 56));

        // ── Card ──────────────────────────────────────────────────
        VBox card = new VBox(0);
        card.setMaxWidth(380);
        card.setAlignment(Pos.CENTER_LEFT);

        // Header
        Label icon = new Label("📝");
        icon.setFont(Font.font(28));
        VBox.setMargin(icon, new Insets(0, 0, 12, 0));

        Label heading = new Label("Create account");
        heading.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 26));
        heading.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        Label subhead = new Label("Join LibraryOS as a member");
        subhead.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
        subhead.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        VBox.setMargin(subhead, new Insets(4, 0, 28, 0));

        // Fields
        TextField nameField = styledField("Full name", false);
        TextField emailField = styledField("Email address", false);
        TextField mobileField = styledField("Mobile number (10 digits)", false);
        PasswordField pwdField = new PasswordField();
        pwdField.setPromptText("Password (min 6 characters)");
        pwdField.setMaxWidth(Double.MAX_VALUE);
        ThemeUtil.styleInput(pwdField);

        Label msg = new Label();
        msg.setWrapText(true);
        msg.setMaxWidth(Double.MAX_VALUE);

        Button signupBtn = new Button("Create Account");
        signupBtn.setMaxWidth(Double.MAX_VALUE);
        signupBtn.setFont(Font.font(ThemeUtil.FONT_BODY, FontWeight.MEDIUM, 14));
        signupBtn.setStyle(ThemeUtil.btnPrimary() + "-fx-padding:13 22 13 22;");
        ThemeUtil.hoverScale(signupBtn);

        Button loginBtn = new Button("Already have an account? Sign in");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
        loginBtn.setStyle(ThemeUtil.btnSecondary() + "-fx-padding:12 22 12 22;");
        loginBtn.setOnAction(e -> new LoginController().show(stage));

        // ── Wire signup ───────────────────────────────────────────
        signupBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String mobile = mobileField.getText().trim();
            String pass = pwdField.getText();

            // Validation
            if (name.isEmpty() || email.isEmpty() || mobile.isEmpty() || pass.isEmpty()) {
                ThemeUtil.showMsg(msg, "Please fill in all fields.", true);
                return;
            }
            if (!email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
                ThemeUtil.showMsg(msg, "Please enter a valid email address.", true);
                return;
            }
            if (!mobile.matches("^[0-9]{10}$")) {
                ThemeUtil.showMsg(msg, "Mobile number must be exactly 10 digits.", true);
                return;
            }
            if (pass.length() < 6) {
                ThemeUtil.showMsg(msg, "Password must be at least 6 characters.", true);
                return;
            }

            String orig = signupBtn.getText();
            signupBtn.setText("Creating…");
            signupBtn.setDisable(true);

            try (Connection con = DBConnection.getConnection()) {
                // Duplicate email check
                PreparedStatement chk = con.prepareStatement(
                        "SELECT member_id FROM Members WHERE email = ?");
                chk.setString(1, email);
                if (chk.executeQuery().next()) {
                    ThemeUtil.showMsg(msg, "An account with this email already exists.", true);
                    return;
                }

                // NOTE: role is always USER — admin cannot self-assign
                String sql = "INSERT INTO Members(member_name, email, mobile_number, role, user_password) " +
                        "VALUES (?, ?, ?, 'USER', ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, mobile);
                ps.setString(4, PasswordUtil.hash(pass)); // ← BCrypt hash
                ps.executeUpdate();

                ThemeUtil.showMsg(msg, "Account created! Redirecting to login…", false);
                nameField.clear();
                emailField.clear();
                mobileField.clear();
                pwdField.clear();

                javafx.animation.PauseTransition pt = new javafx.animation.PauseTransition(
                        javafx.util.Duration.millis(1200));
                pt.setOnFinished(ev -> new LoginController().show(stage));
                pt.play();

            } catch (Exception ex) {
                ThemeUtil.showMsg(msg, "Registration failed — please try again.", true);
                ex.printStackTrace();
            } finally {
                signupBtn.setText(orig);
                signupBtn.setDisable(false);
            }
        });

        VBox.setMargin(nameField, new Insets(6, 0, 14, 0));
        VBox.setMargin(emailField, new Insets(6, 0, 14, 0));
        VBox.setMargin(mobileField, new Insets(6, 0, 14, 0));
        VBox.setMargin(pwdField, new Insets(6, 0, 22, 0));
        VBox.setMargin(signupBtn, new Insets(0, 0, 12, 0));
        VBox.setMargin(msg, new Insets(8, 0, 0, 0));

        card.getChildren().addAll(
                icon, heading, subhead,
                fieldLbl("Full Name"), nameField,
                fieldLbl("Email"), emailField,
                fieldLbl("Mobile"), mobileField,
                fieldLbl("Password"), pwdField,
                signupBtn, loginBtn, msg);

        root.getChildren().add(card);

        Scene scene = new Scene(root, 500, 640);
        stage.setScene(scene);
        stage.show();
        ThemeUtil.staggerChildren(card, 60);
    }

    private TextField styledField(String prompt, boolean isPass) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(Double.MAX_VALUE);
        ThemeUtil.styleInput(tf);
        return tf;
    }

    private Label fieldLbl(String text) {
        Label l = new Label(text.toUpperCase());
        l.setFont(Font.font(ThemeUtil.FONT_BODY, 10));
        l.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        l.setStyle("-fx-letter-spacing:0.8px;");
        return l;
    }
}