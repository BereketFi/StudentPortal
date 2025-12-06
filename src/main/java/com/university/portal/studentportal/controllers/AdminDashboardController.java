package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.utils.SceneSwitcher;
import com.university.portal.studentportal.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AdminDashboardController {

    @FXML
    private Label lblWelcome; // optional if present in FXML

    @FXML
    public void initialize() {
        var user = SessionManager.getCurrentUser();
        if (user != null && lblWelcome != null) {
            lblWelcome.setText("Welcome, " + user.getUsername() + " (Admin)");
        }
    }

    @FXML
    private void openManageStudents() {
        Stage stage = (Stage) (lblWelcome != null ? lblWelcome.getScene().getWindow() :
                // fallback: get any visible stage
                javafx.stage.Window.getWindows().stream().filter(javafx.stage.Window::isShowing).findFirst().map(w -> (Stage) w).orElse(null));
        if (stage != null) {
            SceneSwitcher.switchTo(stage, "/fxml/admin_manage_students.fxml", "Manage Students");
        } else {
            System.err.println("openManageStudents: Could not determine Stage.");
        }
    }

    @FXML
    private void openManageCourses() {
        System.out.println("openManageCourses: not implemented yet.");
    }

    @FXML
    private void openSettings() {
        Stage stage = (Stage) (lblWelcome != null ? lblWelcome.getScene().getWindow() :
                javafx.stage.Window.getWindows().stream().filter(javafx.stage.Window::isShowing).findFirst().map(w -> (Stage) w).orElse(null));
        if (stage != null) {
            SceneSwitcher.switchTo(stage, "/fxml/admin_settings.fxml", "Settings");
        }
    }

    @FXML
    private void logout() {
        SessionManager.clear();
        Stage stage = (Stage) (lblWelcome != null ? lblWelcome.getScene().getWindow() :
                javafx.stage.Window.getWindows().stream().filter(javafx.stage.Window::isShowing).findFirst().map(w -> (Stage) w).orElse(null));
        if (stage != null) {
            SceneSwitcher.switchTo(stage, "/fxml/login.fxml", "Login");
        }
    }
}
