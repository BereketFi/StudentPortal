package com.university.portal.studentportal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {

    private static final String START_FXML = "/fxml/login.fxml";
    private static final String STYLESHEET = "/css/styles.css";

    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(START_FXML));
            Scene scene = new Scene(root, 800, 600);

            // try to load stylesheet but don't crash if missing
            try {
                scene.getStylesheets().add(getClass().getResource(STYLESHEET).toExternalForm());
            } catch (Exception ex) {
                System.err.println("Warning: stylesheet not found: " + STYLESHEET);
            }

            primaryStage.setTitle("Student Portal");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(700);
            primaryStage.setMinHeight(500);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Startup error");
            a.setHeaderText("Could not start application");
            a.setContentText("Make sure /fxml/login.fxml exists and is valid. See console for details.");
            a.showAndWait();
            // exit gracefully
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
