package com.educore;

import com.educore.dao.UserAccountDAO;
import com.educore.dao.UserAccountDAOImpl;
import com.educore.exception.NotFoundException;
import com.educore.model.UserAccount;
import com.educore.service.AuthService;
import com.educore.util.DatabaseSetup;
import com.educore.util.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static final String ADMIN_USERNAME = "Bashar Ahmed";
    private static final String ADMIN_PASSWORD = "edu.bashar";

    @Override
    public void start(Stage stage) {
        DatabaseSetup.createTables();
        setupAdminAccount();

        SceneManager.init(stage);
        SceneManager.switchTo("login.fxml", "EduCore - Login");
    }

    private void setupAdminAccount() {
        UserAccountDAO dao = new UserAccountDAOImpl();
        try {
            dao.findByUsername(ADMIN_USERNAME.toLowerCase());
        } catch (NotFoundException e) {
            for (UserAccount account : dao.findAll()) {
                if ("ADMIN".equals(account.getRole())) {
                    dao.delete(account.getId());
                }
            }
            new AuthService(dao).register(ADMIN_USERNAME, ADMIN_PASSWORD, "ADMIN", "A1");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}