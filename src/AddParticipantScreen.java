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

public class AddParticipantScreen {
    private Scene scene;

    public AddParticipantScreen(Stage stage, int eventId) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("إضافة مشارك للفعالية");
        ComboBox<String> memberBox = new ComboBox<>();
        memberBox.setPromptText("اختر العضو");
        TextField pointsField = new TextField();
        pointsField.setPromptText("النقاط");

        // تحميل الأعضاء
        try (Connection conn = Database.getConnection()) {
            String query = "SELECT id, full_name FROM Users WHERE role = 'member'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            ObservableList<String> members = FXCollections.observableArrayList();
            while (rs.next()) {
                members.add(rs.getInt("id") + " - " + rs.getString("full_name"));
            }
            memberBox.setItems(members);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Button addButton = new Button("إضافة");
        Label statusLabel = new Label();

        addButton.setOnAction(e -> {
            String selectedMember = memberBox.getValue();
            String points = pointsField.getText();

            if (selectedMember == null || points.isEmpty()) {
                statusLabel.setText("يرجى تعبئة جميع الحقول.");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            int userId = Integer.parseInt(selectedMember.split(" - ")[0]);
            int pointsValue = Integer.parseInt(points);

            // إضافة العضو للفعالية
            try (Connection conn = Database.getConnection()) {
                String query = "INSERT INTO event_participations (event_id, user_id, points) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, eventId);
                stmt.setInt(2, userId);
                stmt.setInt(3, pointsValue);
                stmt.executeUpdate();

                statusLabel.setText("تمت إضافة المشارك بنجاح!");
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (Exception ex) {
                ex.printStackTrace();
                statusLabel.setText("حدث خطأ أثناء إضافة المشارك.");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        });

        Button backButton = new Button("رجوع");
        backButton.setOnAction(e -> stage.setScene(new EventScreen(stage, eventId, "admin").getScene()));

        root.getChildren().addAll(titleLabel, memberBox, pointsField, addButton, backButton, statusLabel);
        scene = new Scene(root, 400, 400);
    }

    public Scene getScene() {
        return scene;
    }
}