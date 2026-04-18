package com.example.project;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AddMemberScreen {
    private Scene scene;

    public AddMemberScreen(Stage stage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("تسجيل عضو جديد");
        TextField nameField = new TextField();
        nameField.setPromptText("اسم العضو كاملاً");

        TextField emailField = new TextField();
        emailField.setPromptText("البريد الإلكتروني");

        TextField phoneField = new TextField();
        phoneField.setPromptText("رقم الجوال");

        TextField pass = new TextField();
        pass.setPromptText("الرقم السري");

        ComboBox<String> committeeBox = new ComboBox<>();
        committeeBox.setPromptText("اختر اللجنة");

        // جلب أسماء اللجان من قاعدة البيانات
        try (Connection conn = Database.getConnection()) {
            String query = "SELECT name FROM Committees";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            ObservableList<String> committees = FXCollections.observableArrayList();
            while (rs.next()) {
                committees.add(rs.getString("name"));
            }
            committeeBox.setItems(committees);

        } catch (Exception e) {
            e.printStackTrace();
        }

        Button addButton = new Button("إضافة العضو");
        Label statusLabel = new Label();

        addButton.setOnAction(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            String password = pass.getText();
            String selectedCommittee = committeeBox.getValue();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || selectedCommittee == null) {
                statusLabel.setText("يرجى تعبئة جميع الحقول.");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            // إضافة العضو إلى قاعدة البيانات
            try (Connection conn = Database.getConnection()) {
                String query = "INSERT INTO Users (full_name, email, phone_number,password, role, committee_id) VALUES (?, ?, ?,?, 'member', " +
                        "(SELECT id FROM Committees WHERE name = ?))";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, phone);
                stmt.setString(4, password);
                stmt.setString(5, selectedCommittee);

                stmt.executeUpdate();
                statusLabel.setText("تمت إضافة العضو بنجاح!");
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (Exception ex) {
                ex.printStackTrace();
                statusLabel.setText("حدث خطأ أثناء إضافة العضو.");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        });

        Button backButton = new Button("رجوع");
        backButton.setOnAction(e -> stage.setScene(new AdminDashboard(stage).getScene()));

        root.getChildren().addAll(titleLabel, nameField, emailField, phoneField,pass, committeeBox, addButton, backButton, statusLabel);
        scene = new Scene(root, 400, 400);
    }

    public Scene getScene() {
        return scene;
    }
}