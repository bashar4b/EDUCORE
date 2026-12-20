package com.educore.controller;

import com.educore.dao.UserAccountDAOImpl;
import com.educore.exception.AuthenticationException;
import com.educore.model.UserAccount;
import com.educore.service.AuthService;
import com.educore.service.SessionManager;
import com.educore.util.SceneManager;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

public class LoginController {

    // نفس مقاسات صورة التصميم
    private static final double DESIGN_WIDTH = 1672;
    private static final double DESIGN_HEIGHT = 941;

    @FXML
    private StackPane loginRoot;

    @FXML
    private Pane designPane;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    // يظهر الباسورد كنص عادي عند الضغط على العين
    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Label errorLabel;

    private final AuthService authService = new AuthService(new UserAccountDAOImpl());

    @FXML
    private void initialize() {
        // التصميم كله يكبر ويصغر مع حجم النافذة
        DoubleBinding scale = Bindings.createDoubleBinding(
                () -> Math.max(0.1, Math.min(
                        loginRoot.getWidth() / DESIGN_WIDTH,
                        loginRoot.getHeight() / DESIGN_HEIGHT)),
                loginRoot.widthProperty(), loginRoot.heightProperty());
        designPane.scaleXProperty().bind(scale);
        designPane.scaleYProperty().bind(scale);

        // الحقل المخفي ما ياخذ مساحة
        passwordVisibleField.managedProperty().bind(passwordVisibleField.visibleProperty());
        passwordField.managedProperty().bind(passwordField.visibleProperty());

        // الحقلين دايماً فيهم نفس النص
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
    }

    @FXML
    private void togglePassword() {
        boolean show = !passwordVisibleField.isVisible();

        passwordVisibleField.setVisible(show);
        passwordField.setVisible(!show);

        TextField active = show ? passwordVisibleField : passwordField;
        active.requestFocus();
        active.positionCaret(active.getText().length());
    }

    @FXML
    private void handleLogin() {
        errorLabel.setText("");

        try {
            UserAccount account = authService.login(
                    usernameField.getText(), passwordField.getText());
            SessionManager.login(account);
            openDashboard();

        } catch (AuthenticationException e) {
            errorLabel.setText(e.getMessage());
            passwordField.clear();
        } catch (RuntimeException e) {
            e.printStackTrace();
            errorLabel.setText("Unexpected error. Please try again.");
        }
    }

    // كل الأدوار تفتح نفس الواجهة، والقائمة تتغير حسب الدور داخل MainDashboardController
    private void openDashboard() {
        SceneManager.switchTo("main_dashboard.fxml", "EduCore");
    }
}