package com.example.project;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EventScreen {
    private Scene scene;

    public EventScreen(Stage stage, int eventId, String role) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        Label titleLabel = new Label();
        TableView<Participant> table = new TableView<>();
        table.setEditable(false);

        TableColumn<Participant, String> nameColumn = new TableColumn<>("اسم العضو");
        nameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        nameColumn.setMinWidth(200);

        TableColumn<Participant, Integer> pointsColumn = new TableColumn<>("النقاط");
        pointsColumn.setCellValueFactory(data -> data.getValue().pointsProperty().asObject());
        pointsColumn.setMinWidth(100);

        table.getColumns().addAll(nameColumn, pointsColumn);

        Button addParticipantButton = new Button("إضافة مشارك");
        addParticipantButton.setVisible(role.equals("admin"));

        // تحميل بيانات الفعالية
        ObservableList<Participant> participants = FXCollections.observableArrayList();
        try (Connection conn = Database.getConnection()) {
            String eventQuery = "SELECT name FROM Events WHERE id = ?";
            PreparedStatement eventStmt = conn.prepareStatement(eventQuery);
            eventStmt.setInt(1, eventId);
            ResultSet eventRs = eventStmt.executeQuery();
            if (eventRs.next()) {
                titleLabel.setText(eventRs.getString("name"));
            }

            String participantsQuery = "SELECT u.full_name, ep.points FROM event_participations ep " +
                    "JOIN Users u ON ep.user_id = u.id WHERE ep.event_id = ?";
            PreparedStatement participantsStmt = conn.prepareStatement(participantsQuery);
            participantsStmt.setInt(1, eventId);
            ResultSet participantsRs = participantsStmt.executeQuery();

            while (participantsRs.next()) {
                String name = participantsRs.getString("full_name");
                int points = participantsRs.getInt("points");
                participants.add(new Participant(name, points));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        table.setItems(participants);

        addParticipantButton.setOnAction(e -> stage.setScene(new AddParticipantScreen(stage, eventId).getScene()));

        Button backButton = new Button("رجوع");
        backButton.setOnAction(e -> stage.setScene(new HomeScreen(stage, role).getScene()));

        HBox buttons = new HBox(10, backButton, addParticipantButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        root.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        root.setCenter(table);
        root.setBottom(buttons);

        scene = new Scene(root, 600, 400);
    }

    public Scene getScene() {
        return scene;
    }
}