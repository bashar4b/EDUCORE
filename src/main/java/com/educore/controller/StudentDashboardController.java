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

public class StudentDashboardController {

    private static final Map<String, String> SECTIONS = Map.of(
            "My Profile", "student_profile.fxml",
            "My Schedule", "my_schedule.fxml");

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
        open("My Profile");   // الملف الشخصي هو الشاشة الافتتاحية
    }

    @FXML
    private void showSection(ActionEvent event) {
        open(((Button) event.getSource()).getText());
    }

    private void open(String sectionName) {
        String fxml = SECTIONS.get(sectionName);
        if (fxml == null) {
            contentPane.getChildren().setAll(new Label(sectionName + " (coming soon)"));
            return;
        }
        try {
            contentPane.getChildren().setAll(SceneManager.loadView(fxml));
        } catch (RuntimeException e) {
            e.printStackTrace();
            AlertHelper.showError("Cannot open " + sectionName);
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneManager.switchTo("login.fxml", "EduCore - Login");
    }
}