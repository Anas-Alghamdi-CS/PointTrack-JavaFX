package com.example.project;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class HomeScreen {
    private Scene scene;

    public HomeScreen(Stage stage, String role) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("الصفحة الرئيسية");
        FlowPane eventsPane = new FlowPane(10, 10);
        eventsPane.setPadding(new Insets(20));
        eventsPane.setAlignment(Pos.CENTER);

        Button adminMenuButton = new Button("القائمة الإدارية");
        adminMenuButton.setVisible(role.equals("admin"));

        adminMenuButton.setOnAction(e -> stage.setScene(new AdminDashboard(stage).getScene()));

        Button logoutButton = new Button("تسجيل الخروج");
        logoutButton.setOnAction(e -> stage.setScene(new LoginScreen(stage).getScene()));

        // جلب الفعاليات من قاعدة البيانات وعرضها
        try (Connection conn = Database.getConnection()) {
            String query = "SELECT id, name FROM Events";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int eventId = rs.getInt("id");
                String eventName = rs.getString("name");

                Button eventButton = new Button(eventName);
                eventButton.setMinWidth(120);
                eventButton.setOnAction(e -> stage.setScene(new EventScreen(stage, eventId, role).getScene()));
                eventsPane.getChildren().add(eventButton);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        root.getChildren().addAll(titleLabel, eventsPane, adminMenuButton,logoutButton);
        scene = new Scene(root, 600, 400);
    }

    public Scene getScene() {
        return scene;
    }
}
