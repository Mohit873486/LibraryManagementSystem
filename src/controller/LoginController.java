package controller;

import db.DBConnection;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import util.PasswordUtil;
import util.ThemeUtil;

import java.sql.*;

public class LoginController {

    public void show(Stage stage) {
        stage.setTitle("LibraryOS — Login");
        stage.setWidth(900);
        stage.setHeight(580);
        stage.setResizable(false);
        stage.centerOnScreen();

        HBox root = new HBox();
        root.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";");

        VBox brand = buildBrandPanel();
        brand.setPrefWidth(370);

        VBox formPanel = buildFormPanel(stage);
        HBox.setHgrow(formPanel, Priority.ALWAYS);

        root.getChildren().addAll(brand, formPanel);

        Scene scene = new Scene(root, 900, 580);
        try {
            var css = getClass().getResource("/style/style.css");
            if (css != null)
                scene.getStylesheets().add(css.toExternalForm());
        } catch (Exception ignored) {
        }

        stage.setScene(scene);
        stage.show();
        ThemeUtil.slideUp(formPanel, 80);
    }

    private VBox buildBrandPanel() {
        VBox panel = new VBox();
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(56, 48, 56, 48));
        panel.setStyle(
                "-fx-background-color:" + ThemeUtil.BG_SURFACE + ";" +
                        "-fx-border-color:transparent " + ThemeUtil.BORDER + " transparent transparent;" +
                        "-fx-border-width:0 1 0 0;");

        Label icon = new Label("📚");
        icon.setFont(Font.font(52));
        VBox.setMargin(icon, new Insets(0, 0, 20, 0));

        Label title = new Label("LibraryOS");
        title.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 32));
        title.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        Label sub = new Label("Management Portal");
        sub.setFont(Font.font(ThemeUtil.FONT_BODY, 14));
        sub.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        VBox.setMargin(sub, new Insets(4, 0, 40, 0));

        String[][] features = {
                { "📖", "Full book inventory & CRUD" },
                { "👤", "Member management & wallet" },
                { "🔄", "Issue / return with fine logic" },
                { "💳", "Payment dashboard & receipts" },
                { "🔔", "Real-time notifications" }
        };
        VBox featureList = new VBox(12);
        for (String[] f : features) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            Label ico = new Label(f[0]);
            ico.setFont(Font.font(15));
            Label txt = new Label(f[1]);
            txt.setFont(Font.font(ThemeUtil.FONT_BODY, 13));
            txt.setTextFill(Color.web(ThemeUtil.TEXT_SECONDARY));
            row.getChildren().addAll(ico, txt);
            featureList.getChildren().add(row);
        }

        Label version = new Label("v2.1  ·  Industry Edition");
        version.setFont(Font.font(ThemeUtil.FONT_BODY, 10.5));
        version.setTextFill(Color.web(ThemeUtil.GOLD));
        version.setStyle(
                "-fx-background-color:rgba(201,168,76,0.10);" +
                        "-fx-background-radius:6;-fx-border-color:rgba(201,168,76,0.25);" +
                        "-fx-border-radius:6;-fx-border-width:1;-fx-padding:5 10 5 10;");
        VBox.setMargin(version, new Insets(36, 0, 0, 0));

        panel.getChildren().addAll(icon, title, sub, featureList, version);
        ThemeUtil.staggerChildren(panel, 60);
        return panel;
    }

    private VBox buildFormPanel(Stage stage) {
        VBox panel = new VBox();
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(0, 60, 0, 60));
        panel.setStyle("-fx-background-color:" + ThemeUtil.BG_PAGE + ";");

        VBox form = new VBox(0);
        form.setMaxWidth(340);
        form.setAlignment(Pos.CENTER_LEFT);

        Label heading = new Label("Welcome back");
        heading.setFont(Font.font(ThemeUtil.FONT_DISPLAY, FontWeight.BOLD, 28));
        heading.setTextFill(Color.web(ThemeUtil.TEXT_PRIMARY));

        Label subhead = new Label("Sign in to your account");
        subhead.setFont(Font.font(ThemeUtil.FONT_BODY, 13.5));
        subhead.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        VBox.setMargin(subhead, new Insets(4, 0, 32, 0));

        Label userLbl = fieldLabel("Username");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setMaxWidth(Double.MAX_VALUE);
        ThemeUtil.styleInput(usernameField);
        VBox.setMargin(usernameField, new Insets(6, 0, 16, 0));

        Label passLbl = fieldLabel("Password");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setMaxWidth(Double.MAX_VALUE);
        ThemeUtil.styleInput(passwordField);

        TextField passwordVisible = new TextField();
        passwordVisible.setPromptText("Enter your password");
        passwordVisible.setMaxWidth(Double.MAX_VALUE);
        passwordVisible.setVisible(false);
        passwordVisible.setManaged(false);
        ThemeUtil.styleInput(passwordVisible);

        passwordField.textProperty().addListener((o, ov, nv) -> {
            if (!passwordVisible.isFocused())
                passwordVisible.setText(nv);
        });
        passwordVisible.textProperty().addListener((o, ov, nv) -> {
            if (!passwordField.isFocused())
                passwordField.setText(nv);
        });

        final boolean[] showing = { false };
        Button eyeBtn = new Button("👁");
        eyeBtn.setStyle(
                "-fx-background-color:transparent;-fx-cursor:hand;" +
                        "-fx-opacity:0.45;-fx-font-size:13;-fx-padding:4 8 4 8;");
        eyeBtn.setOnAction(e -> {
            showing[0] = !showing[0];
            passwordField.setVisible(!showing[0]);
            passwordField.setManaged(!showing[0]);
            passwordVisible.setVisible(showing[0]);
            passwordVisible.setManaged(showing[0]);
            eyeBtn.setText(showing[0] ? "🙈" : "👁");
        });

        StackPane passWrap = new StackPane(passwordField, passwordVisible, eyeBtn);
        StackPane.setAlignment(eyeBtn, Pos.CENTER_RIGHT);
        StackPane.setMargin(eyeBtn, new Insets(0, 6, 0, 0));
        VBox.setMargin(passWrap, new Insets(6, 0, 0, 0));

        CheckBox remember = new CheckBox("Remember me");
        remember.setFont(Font.font(ThemeUtil.FONT_BODY, 12.5));
        remember.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));

        Label forgot = new Label("Forgot password?");
        forgot.setFont(Font.font(ThemeUtil.FONT_BODY, 12.5));
        forgot.setTextFill(Color.web(ThemeUtil.GOLD));
        forgot.setCursor(javafx.scene.Cursor.HAND);
        forgot.setOnMouseEntered(e -> forgot.setTextFill(Color.web(ThemeUtil.GOLD_LIGHT)));
        forgot.setOnMouseExited(e -> forgot.setTextFill(Color.web(ThemeUtil.GOLD)));

        HBox optRow = new HBox();
        HBox.setHgrow(remember, Priority.ALWAYS);
        optRow.setAlignment(Pos.CENTER);
        optRow.getChildren().addAll(remember, forgot);
        VBox.setMargin(optRow, new Insets(14, 0, 28, 0));

        Button loginBtn = new Button("Sign In");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setFont(Font.font(ThemeUtil.FONT_BODY, FontWeight.MEDIUM, 14));
        loginBtn.setStyle(ThemeUtil.btnPrimary() + "-fx-padding:13 22 13 22;");
        ThemeUtil.hoverScale(loginBtn);

        HBox divider = dividerRow("or");
        VBox.setMargin(divider, new Insets(20, 0, 16, 0));

        Button signupBtn = new Button("Create New Account");
        signupBtn.setMaxWidth(Double.MAX_VALUE);
        signupBtn.setFont(Font.font(ThemeUtil.FONT_BODY, 13.5));
        signupBtn.setStyle(ThemeUtil.btnSecondary() + "-fx-padding:12 22 12 22;");
        signupBtn.setOnAction(e -> new SignupController().show(stage));

        Label msg = new Label();
        msg.setWrapText(true);
        msg.setMaxWidth(Double.MAX_VALUE);
        msg.setAlignment(Pos.CENTER);
        VBox.setMargin(msg, new Insets(14, 0, 0, 0));

        Runnable doLogin = () -> handleLogin(
                stage, usernameField, passwordField, passwordVisible, showing, loginBtn, msg);
        loginBtn.setOnAction(e -> doLogin.run());
        form.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ENTER)
                doLogin.run();
        });

        form.getChildren().addAll(
                heading, subhead,
                userLbl, usernameField,
                passLbl, passWrap,
                optRow, loginBtn,
                divider, signupBtn, msg);

        panel.getChildren().add(form);
        return panel;
    }

    private void handleLogin(Stage stage,
            TextField usernameField,
            PasswordField passwordField,
            TextField passwordVisible,
            boolean[] showing,
            Button loginBtn, Label msg) {

        String username = usernameField.getText().trim();
        String password = showing[0] ? passwordVisible.getText() : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            ThemeUtil.showMsg(msg, "Please fill in all fields.", true);
            ThemeUtil.shake(loginBtn);
            return;
        }

        String orig = loginBtn.getText();
        loginBtn.setText("Verifying…");
        loginBtn.setDisable(true);

        PauseTransition delay = new PauseTransition(Duration.millis(150));
        delay.setOnFinished(ev -> {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT * FROM Members WHERE member_name = ?");
                ps.setString(1, username);
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    ThemeUtil.showMsg(msg, "No account found with that username.", true);
                    ThemeUtil.shake(loginBtn);
                    loginBtn.setText(orig);
                    loginBtn.setDisable(false);
                    return;
                }

                String storedPass = rs.getString("user_password");
                boolean passOk;
                try {
                    passOk = PasswordUtil.verifyLegacy(password, storedPass);
                } catch (Exception ex) {
                    passOk = password.equals(storedPass);
                }

                if (!passOk) {
                    ThemeUtil.showMsg(msg, "Incorrect password. Please try again.", true);
                    ThemeUtil.shake(loginBtn);
                    loginBtn.setText(orig);
                    loginBtn.setDisable(false);
                    return;
                }

                if (rs.getBoolean("is_blocked")) {
                    ThemeUtil.showMsg(msg, "Account is blocked. Contact an administrator.", true);
                    loginBtn.setText(orig);
                    loginBtn.setDisable(false);
                    return;
                }

                // FIX: Role-based routing — USER and ADMIN go to different screens
                String role = rs.getString("role");
                int memberId = rs.getInt("member_id");

                ThemeUtil.showMsg(msg,
                        "ADMIN".equals(role)
                                ? "Admin access granted — loading dashboard…"
                                : "Welcome back, " + username + "!",
                        false);

                loginBtn.setText(orig);
                loginBtn.setDisable(false);

                PauseTransition nav = new PauseTransition(Duration.millis(800));
                nav.setOnFinished(e2 -> {
                    try {
                        if ("ADMIN".equals(role)) {
                            new DashboardController().showDashboard(stage);
                        } else {
                            // Regular members see the full dashboard for now.
                            // Replace with new MemberPortalController(memberId) when built.
                            new DashboardController().showDashboard(stage);
                        }
                    } catch (Exception navEx) {
                        navEx.printStackTrace();
                        ThemeUtil.showMsg(msg, "Navigation error: " + navEx.getMessage(), true);
                    }
                });
                nav.play();

            } catch (Exception ex) {
                ex.printStackTrace();
                ThemeUtil.showMsg(msg, "Database error: " + ex.getMessage(), true);
                loginBtn.setText(orig);
                loginBtn.setDisable(false);
            }
        });
        delay.play();
    }

    private Label fieldLabel(String text) {
        Label l = new Label(text.toUpperCase());
        l.setFont(Font.font(ThemeUtil.FONT_BODY, 10.5));
        l.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        l.setStyle("-fx-letter-spacing:0.8px;");
        return l;
    }

    private HBox dividerRow(String text) {
        Region left = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        Region right = new Region();
        HBox.setHgrow(right, Priority.ALWAYS);
        left.setPrefHeight(1);
        left.setStyle("-fx-background-color:rgba(255,255,255,0.07);");
        right.setPrefHeight(1);
        right.setStyle("-fx-background-color:rgba(255,255,255,0.07);");
        Label or = new Label(text);
        or.setFont(Font.font(ThemeUtil.FONT_BODY, 12));
        or.setTextFill(Color.web(ThemeUtil.TEXT_MUTED));
        HBox row = new HBox(12, left, or, right);
        row.setAlignment(Pos.CENTER);
        return row;
    }
}
