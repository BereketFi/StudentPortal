package com.university.portal.studentportal.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Minimal controller for login.fxml.
 * Add authentication logic later.
 */
public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMessage;

    /**
     * This method is called by the FXMLLoader after the FXML elements are loaded.
     * Keep it empty or use it to initialize controls.
     */
    @FXML
    public void initialize() {
        lblMessage.setText("");
    }

    /**
     * Called when the Login button is pressed.
     * Right now it only performs a basic non-empty check.
     * Replace with real authentication later.
     */
    @FXML
    private void handleLogin() {
        String user = txtUsername.getText();
        String pass = txtPassword.getText();

        if (user == null || user.isBlank() || pass == null || pass.isBlank()) {
            lblMessage.setText("Please enter username and password.");
            return;
        }

        // Placeholder behavior: accept "admin"/"admin" as test credentials
        if (user.equals("admin") && pass.equals("admin")) {
            lblMessage.setStyle("-fx-text-fill: green;");
            lblMessage.setText("Login OK (demo). Replace with DB authentication.");
            // Later: switch scene to admin/dashboard using your SceneSwitcher
        } else {
            lblMessage.setStyle("-fx-text-fill: red;");
            lblMessage.setText("Invalid credentials (demo).");
        }
    }
}
