package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.SettingsDAO;
import com.university.portal.studentportal.utils.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class StudentDashboardController {

    @FXML private ListView<String> coursesList;
    @FXML private ListView<String> announcementsList;
    @FXML private Button btnRegister;

    private final SettingsDAO settingsDAO = new SettingsDAO();

    @FXML
    public void initialize() {
        // existing sample items...
        coursesList.getItems().addAll("Computer Networks", "Database Systems");
        announcementsList.getItems().addAll("Midterm exam next week");

        // toggle register visibility based on system setting
        boolean enabled = settingsDAO.isEnabled("student_registration_enabled");
        if (btnRegister != null) {
            btnRegister.setVisible(enabled);
            btnRegister.setManaged(enabled);
        }
    }

    @FXML
    private void openRegistration() {
        Stage stage = (Stage) btnRegister.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/student_registration.fxml", "Student Registration");
    }

    @FXML
    private void logout() {
        Stage stage = (Stage) coursesList.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/login.fxml", "Login");
    }
}
