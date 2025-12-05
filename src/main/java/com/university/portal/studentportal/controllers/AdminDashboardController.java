package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.utils.SceneSwitcher;
import com.university.portal.studentportal.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AdminDashboardController {

    @FXML
    private Label lblWelcome;

    @FXML
    public void initialize() {
        var user = SessionManager.getCurrentUser();
        if (user != null) {
            lblWelcome.setText("Welcome, " + user.getUsername() + " (Admin)");
        } else {
            lblWelcome.setText("Welcome, Admin");
        }
    }

    @FXML
    private void openManageStudents() {
        Stage stage = (Stage) lblWelcome.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/admin_manage_students.fxml", "Manage Students");
    }

    @FXML
    private void openSettings() {
        Stage stage = (Stage) lblWelcome.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/admin_settings.fxml", "Settings");
    }

    @FXML
    private void logout() {
        SessionManager.clear();
        Stage stage = (Stage) lblWelcome.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/login.fxml", "Login");
    }
}
