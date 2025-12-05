package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.utils.SceneSwitcher;
import com.university.portal.studentportal.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class StudentDashboardController {

    @FXML
    private Label lblWelcome;

    @FXML
    public void initialize() {
        var user = SessionManager.getCurrentUser();
        if (user != null) {
            lblWelcome.setText("Welcome, " + user.getUsername());
        } else {
            lblWelcome.setText("Welcome, Student");
        }
    }

    @FXML
    private void openProfile() {
        Stage stage = (Stage) lblWelcome.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/student_profile.fxml", "Profile");
    }

    @FXML
    private void logout() {
        SessionManager.clear();
        Stage stage = (Stage) lblWelcome.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/login.fxml", "Login");
    }
}
