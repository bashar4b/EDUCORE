package com.educore.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class SceneManager {

    private static Stage primaryStage;

    private SceneManager() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    // يفتح شاشة كاملة ويرجع الـ Controller الخاص بها
    public static <T> T switchTo(String fxmlName, String title) {
        if (primaryStage == null) {
            throw new IllegalStateException("SceneManager is not initialized");
        }

        try {
            FXMLLoader loader = new FXMLLoader(locate(fxmlName));
            javafx.scene.Parent root = loader.load();

            if (primaryStage.getScene() == null) {
                primaryStage.setScene(new Scene(root, 1100, 700));
            } else {
                primaryStage.getScene().setRoot(root);
            }
            primaryStage.setTitle(title);
            primaryStage.show();

            return loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("Cannot load screen: " + fxmlName, e);
        }
    }

    // يحمّل جزء من الواجهة (يُعرض داخل لوحة الدور)
    public static javafx.scene.Parent loadView(String fxmlName) {
        try {
            return new FXMLLoader(locate(fxmlName)).load();
        } catch (IOException e) {
            throw new RuntimeException("Cannot load view: " + fxmlName, e);
        }
    }

    private static URL locate(String fxmlName) {
        URL location = SceneManager.class.getResource("/view/" + fxmlName);
        if (location == null) {
            throw new IllegalArgumentException("FXML file not found: " + fxmlName);
        }
        return location;
    }
}