package com.educore.controller;

import com.educore.model.UserAccount;
import com.educore.service.NotificationService;
import com.educore.service.SessionManager;
import com.educore.util.AlertHelper;
import com.educore.util.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.Map;

public class ParentDashboardController {

    private static final Map<String, String> SECTIONS = Map.of(
            "My Children", "student_profile.fxml",
            "Notifications", "notification.fxml",
            "Early Departure", "early_departure.fxml");

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label unreadLabel;

    @FXML
    private StackPane contentPane;

    private final NotificationService notificationService = new NotificationService();

    @FXML
    private void initialize() {
        UserAccount user = SessionManager.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getUsername());
        }
        open("My Children");
    }

    @FXML
    private void showSection(ActionEvent event) {
        open(((Button) event.getSource()).getText());
    }

    private void open(String sectionName) {
        updateUnreadCount();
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

    private void updateUnreadCount() {
        try {
            int count = notificationService.findUnreadForCurrentParent().size();
            unreadLabel.setText(count == 0 ? "No new notifications" : count + " new notification(s)");
        } catch (RuntimeException e) {
            unreadLabel.setText("");
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneManager.switchTo("login.fxml", "EduCore - Login");
    }
}