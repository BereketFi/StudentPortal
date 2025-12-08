package com.university.portal.studentportal.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneSwitcher {

    private static final String STYLESHEET = "/css/styles.css";

    public static void switchTo(Stage stage, String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(SceneSwitcher.class.getResource(fxmlPath));
            Scene scene = new Scene(root);
            // attach stylesheet if available
            try {
                scene.getStylesheets().add(SceneSwitcher.class.getResource(STYLESHEET).toExternalForm());
            } catch (Exception ignored) {
                // ignore missing stylesheet
            }
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
