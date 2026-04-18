package com.example.project;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddEventScreen {
    private Scene scene;

    public AddEventScreen(Stage stage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("إضافة فعالية جديدة");
        TextField nameField = new TextField();
        nameField.setPromptText("اسم الفعالية");
        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("وصف الفعالية");

        Button addButton = new Button("إضافة");
        Label statusLabel = new Label();

        addButton.setOnAction(e -> {
            String name = nameField.getText();
            String description = descriptionField.getText();

            if (name.isEmpty() || description.isEmpty()) {
                statusLabel.setText("يرجى تعبئة جميع الحقول.");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            // إضافة الفعالية إلى قاعدة البيانات
            try (Connection conn = Database.getConnection()) {
                String query = "INSERT INTO Events (name, description, date, created_by) VALUES (?, ?, CURDATE(), 1)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                stmt.setString(2, description);
                stmt.executeUpdate();

                statusLabel.setText("تمت إضافة الفعالية بنجاح!");
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (Exception ex) {
                ex.printStackTrace();
                statusLabel.setText("حدث خطأ أثناء إضافة الفعالية.");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        });

        Button backButton = new Button("رجوع");
        backButton.setOnAction(e -> stage.setScene(new AdminDashboard(stage).getScene()));

        root.getChildren().addAll(titleLabel, nameField, descriptionField, addButton, backButton, statusLabel);
        scene = new Scene(root, 400, 400);
    }

    public Scene getScene() {
        return scene;
    }
}
