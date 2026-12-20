package com.educore.controller;

import com.educore.model.UserAccount;
import com.educore.service.SessionManager;
import com.educore.util.AlertHelper;
import com.educore.util.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.Map;

public class TeacherDashboardController {

    private static final Map<String, String> SECTIONS = Map.of(
            "Students", "student_management.fxml",
            "Parents", "parent_management.fxml",
            "Student Profile", "student_profile.fxml",
            "Homework", "homework.fxml",
            "Exams and Grades", "grade.fxml",
            "Attendance", "attendance.fxml",
            "My Schedule", "my_schedule.fxml",
            "Charts", "charts.fxml");

    @FXML
    private Label welcomeLabel;

    @FXML
    private StackPane contentPane;

    @FXML
    private void initialize() {
        UserAccount user = SessionManager.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getUsername());
        }
    }

    @FXML
    private void showSection(ActionEvent event) {
        Button source = (Button) event.getSource();
        String fxml = SECTIONS.get(source.getText());

        if (fxml == null) {
            contentPane.getChildren().setAll(new Label(source.getText() + " (coming soon)"));
            return;
        }

        try {
            contentPane.getChildren().setAll(SceneManager.loadView(fxml));
        } catch (RuntimeException e) {
            e.printStackTrace();
            AlertHelper.showError("Cannot open " + source.getText());
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneManager.switchTo("login.fxml", "EduCore - Login");
    }
}