package com.university.portal.studentportal.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneSwitcher {

    /**
     * Switches the given stage to the FXML located at resourcePath.
     * resourcePath is classpath-based, e.g. "/fxml/admin_dashboard.fxml"
     */
    public static void switchTo(Stage stage, String resourcePath, String title) {
        try {
            Parent root = FXMLLoader.load(SceneSwitcher.class.getResource(resourcePath));
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
