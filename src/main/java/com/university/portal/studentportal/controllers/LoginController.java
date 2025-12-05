package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.UserDAO;
import com.university.portal.studentportal.models.User;
import com.university.portal.studentportal.utils.SceneSwitcher;
import com.university.portal.studentportal.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMessage;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        lblMessage.setText("");
    }

    @FXML
    private void handleLogin() {
        String user = txtUsername.getText();
        String pass = txtPassword.getText();

        if (user == null || user.isBlank() || pass == null || pass.isBlank()) {
            lblMessage.setStyle("-fx-text-fill: red;");
            lblMessage.setText("Please enter username and password.");
            return;
        }

        User authenticated = userDAO.authenticate(user, pass);
        if (authenticated == null) {
            lblMessage.setStyle("-fx-text-fill: red;");
            lblMessage.setText("Invalid username or password.");
            return;
        }

        // Save session and redirect based on role
        SessionManager.setCurrentUser(authenticated);

        Stage stage = (Stage) txtUsername.getScene().getWindow();
        if ("ADMIN".equalsIgnoreCase(authenticated.getRole())) {
            SceneSwitcher.switchTo(stage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
        } else {
            SceneSwitcher.switchTo(stage, "/fxml/student_dashboard.fxml", "Student Dashboard");
        }
    }
}
