package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.SettingsDAO;
import com.university.portal.studentportal.database.StudentDAO;
import com.university.portal.studentportal.models.Student;
import com.university.portal.studentportal.utils.SceneSwitcher;
import com.university.portal.studentportal.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class StudentRegistrationController {

    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtDepartment;
    @FXML private TextField txtPhone;
    @FXML private TextField txtYear;
    @FXML private TextArea txtAddress;
    @FXML private Label lblMessage;

    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    // Tracks whether we are editing an existing profile or creating a new one
    private Student currentProfile = null;

    @FXML
    public void initialize() {
        lblMessage.setText("");
        // 1) Check feature flag (defensive)
        boolean enabled = settingsDAO.isEnabled("student_registration_enabled");
        if (!enabled) {
            // If admin turned off registration, go back immediately
            showAlertAndGoBack("Registration Disabled", "Student registration is currently disabled by the administrator.");
            return;
        }

        // 2) Check logged-in user
        var user = SessionManager.getCurrentUser();
        if (user == null) {
            // Not logged in -- go to login
            // (This shouldn't normally happen because Student Dashboard only shows Register when logged in)
            Stage stage = getStage();
            if (stage != null) SceneSwitcher.switchTo(stage, "/fxml/login.fxml", "Login");
            return;
        }

        // 3) Load existing student profile (if any)
        try {
            currentProfile = studentDAO.getStudentByUserId(user.getUserId());
        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Error loading profile. See logs.");
            return;
        }

        if (currentProfile != null) {
            // populate fields for editing
            txtFullName.setText(nullSafe(currentProfile.getFullName()));
            txtEmail.setText(nullSafe(currentProfile.getEmail()));
            txtDepartment.setText(nullSafe(currentProfile.getDepartment()));
            txtPhone.setText(nullSafe(currentProfile.getPhone()));
            txtYear.setText(currentProfile.getYear() == null ? "" : currentProfile.getYear().toString());
            txtAddress.setText(nullSafe(currentProfile.getAddress()));
        } else {
            // new profile: clear fields (they should already be empty)
            txtFullName.setText("");
            txtEmail.setText("");
            txtDepartment.setText("");
            txtPhone.setText("");
            txtYear.setText("");
            txtAddress.setText("");
        }
    }

    @FXML
    private void handleSave() {
        lblMessage.setText("");
        lblMessage.setStyle("-fx-text-fill: red;");

        // validation
        String fullName = safeTrim(txtFullName.getText());
        if (fullName == null || fullName.isBlank()) {
            lblMessage.setText("Full name is required.");
            return;
        }
        String email = safeTrim(txtEmail.getText());
        // optional: add email format validation

        Integer year = null;
        String yearText = safeTrim(txtYear.getText());
        if (yearText != null && !yearText.isEmpty()) {
            try {
                year = Integer.parseInt(yearText);
            } catch (NumberFormatException ex) {
                lblMessage.setText("Year must be a number.");
                return;
            }
        }

        // create or update Student object
        if (currentProfile == null) {
            // create new
            Student s = new Student();
            s.setFullName(fullName);
            s.setEmail(email);
            s.setDepartment(safeTrim(txtDepartment.getText()));
            s.setPhone(safeTrim(txtPhone.getText()));
            s.setAddress(safeTrim(txtAddress.getText()));
            s.setYear(year);

            // user must be logged in
            var user = SessionManager.getCurrentUser();
            if (user == null) {
                lblMessage.setText("User session expired. Please login again.");
                return;
            }

            boolean ok = studentDAO.createStudentForUser(user.getUserId(), s);
            if (ok) {
                lblMessage.setStyle("-fx-text-fill: green;");
                lblMessage.setText("Registration saved.");
                // navigate back to student dashboard
                Stage stage = getStage();
                if (stage != null) SceneSwitcher.switchTo(stage, "/fxml/student_dashboard.fxml", "Student Dashboard");
            } else {
                lblMessage.setText("Failed to save registration. Check logs.");
            }

        } else {
            // update existing
            currentProfile.setFullName(fullName);
            currentProfile.setEmail(email);
            currentProfile.setDepartment(safeTrim(txtDepartment.getText()));
            currentProfile.setPhone(safeTrim(txtPhone.getText()));
            currentProfile.setAddress(safeTrim(txtAddress.getText()));
            currentProfile.setYear(year);

            boolean ok = studentDAO.updateStudentProfile(currentProfile);
            if (ok) {
                lblMessage.setStyle("-fx-text-fill: green;");
                lblMessage.setText("Profile updated.");
                Stage stage = getStage();
                if (stage != null) SceneSwitcher.switchTo(stage, "/fxml/student_dashboard.fxml", "Student Dashboard");
            } else {
                lblMessage.setText("Failed to update profile. Check logs.");
            }
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = getStage();
        if (stage != null) SceneSwitcher.switchTo(stage, "/fxml/student_dashboard.fxml", "Student Dashboard");
    }

    // Create a small alert and go back
    private void showAlertAndGoBack(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setContentText(message);
        a.showAndWait();
        Stage stage = getStage();
        if (stage != null) SceneSwitcher.switchTo(stage, "/fxml/student_dashboard.fxml", "Student Dashboard");
    }

    private Stage getStage() {
        // find the stage from any node (use txtFullName or fallback)
        if (txtFullName != null && txtFullName.getScene() != null) {
            return (Stage) txtFullName.getScene().getWindow();
        }
        return (Stage) Stage.getWindows().stream().filter(javafx.stage.Window::isShowing).findFirst().orElse(null);
    }

    // Helpers
    private static String nullSafe(String s) { return s == null ? "" : s; }
    private static String safeTrim(String s) { return s == null ? null : s.trim(); }
}
