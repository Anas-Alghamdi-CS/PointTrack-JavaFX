package com.example.project;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AdminDashboard {
    private Scene scene;

    public AdminDashboard(Stage stage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Button addMemberButton = new Button("تسجيل عضو جديد");
        Button addEventButton = new Button("إضافة فعالية جديدة");
        Button backButton = new Button("رجوع");
        backButton.setOnAction(e -> stage.setScene(new HomeScreen(stage, "admin").getScene()));

        //Button logoutButton = new Button("تسجيل الخروج");

        addMemberButton.setOnAction(e -> stage.setScene(new AddMemberScreen(stage).getScene()));
        addEventButton.setOnAction(e -> stage.setScene(new AddEventScreen(stage).getScene()));

        //logoutButton.setOnAction(e -> stage.setScene(new LoginScreen(stage).getScene()));

        root.getChildren().addAll(addMemberButton, addEventButton,backButton /*, logoutButton*/);
        scene = new Scene(root, 400, 300);
    }

    public Scene getScene() {
        return scene;
    }
}
