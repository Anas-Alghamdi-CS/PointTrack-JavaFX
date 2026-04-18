package com.example.project;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginScreen {
    private Scene scene;

    public LoginScreen(Stage stage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("تسجيل الدخول");
        TextField emailField = new TextField();
        emailField.setPromptText("البريد الإلكتروني");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("كلمة المرور");
        Button loginButton = new Button("تسجيل الدخول");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.getText();

            try (Connection conn = Database.getConnection()) {
                String query = "SELECT role FROM Users WHERE email = ? AND password = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, email);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String role = rs.getString("role");
                    if ("admin".equals(role)) {
                        stage.setScene(new HomeScreen(stage, "admin").getScene());
                        //stage.setScene(new AdminDashboard(stage).getScene());
                    } else {
                        stage.setScene(new HomeScreen(stage, "member").getScene());
                    }
                } else {
                    errorLabel.setText("بيانات الدخول غير صحيحة!");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                errorLabel.setText("حدث خطأ أثناء الاتصال بقاعدة البيانات.");
            }
        });

        root.getChildren().addAll(titleLabel, emailField, passwordField, loginButton, errorLabel);
        scene = new Scene(root, 400, 300);
    }

    public Scene getScene() {
        return scene;
    }
}
