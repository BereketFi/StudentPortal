package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.SettingsDAO;
import com.university.portal.studentportal.database.StudentDAO;
import com.university.portal.studentportal.models.Student;
import com.university.portal.studentportal.utils.SceneSwitcher;
import com.university.portal.studentportal.utils.SessionManager;
import com.university.portal.studentportal.utils.ValidationUtil;
import javafx.application.Platform;
import javafx.concurrent.Task;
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

    @FXML private Button btnSave;               // ensure fx:id present in FXML
    @FXML private ProgressIndicator progressSave; // ensure fx:id present in FXML

    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    // Tracks whether we are editing an existing profile or creating a new one
    private Student currentProfile = null;

    @FXML
    public void initialize() {
        lblMessage.setText("");
        lblMessage.setStyle("-fx-text-fill: red;");

        // ensure progress indicator is hidden initially
        if (progressSave != null) {
            progressSave.setVisible(false);
            progressSave.setManaged(false);
        }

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

        String fullName = safeTrim(txtFullName.getText());
        String email = safeTrim(txtEmail.getText());
        String phone = safeTrim(txtPhone.getText());
        String yearText = safeTrim(txtYear.getText());

        if (fullName == null || fullName.isBlank()) {
            lblMessage.setText("Full name is required.");
            return;
        }
        if (email != null && !email.isBlank() && !ValidationUtil.isEmail(email)) {
            lblMessage.setText("Email format is invalid.");
            return;
        }
        if (phone != null && !phone.isBlank() && !ValidationUtil.isPhone(phone)) {
            lblMessage.setText("Phone format is invalid.");
            return;
        }
        if (yearText != null && !yearText.isBlank() && !ValidationUtil.isInteger(yearText)) {
            lblMessage.setText("Year must be a number.");
            return;
        }

        // Prepare Student object
        Student s = new Student();
        s.setFullName(fullName);
        s.setEmail(email);
        s.setDepartment(safeTrim(txtDepartment.getText()));
        s.setPhone(phone);
        s.setAddress(safeTrim(txtAddress.getText()));
        s.setYear(yearText == null || yearText.isBlank() ? null : Integer.parseInt(yearText));

        // determine if create or update
        if (currentProfile == null) {
            var user = SessionManager.getCurrentUser();
            if (user == null) {
                lblMessage.setText("Session expired. Please login again.");
                return;
            }
            // background create
            runBackgroundSave(() -> studentDAO.createStudentForUser(user.getUserId(), s),
                    "Registration saved.", "Failed to save registration. Check logs.");
        } else {
            // background update
            currentProfile.setFullName(fullName);
            currentProfile.setEmail(email);
            currentProfile.setDepartment(s.getDepartment());
            currentProfile.setPhone(s.getPhone());
            currentProfile.setAddress(s.getAddress());
            currentProfile.setYear(s.getYear());

            runBackgroundSave(() -> studentDAO.updateStudentProfile(currentProfile),
                    "Profile updated.", "Failed to update profile. Check logs.");
        }
    }

    // Background save runner: executes supplier in background and updates UI
    private void runBackgroundSave(DBTask task, String successMsg, String failureMsg) {
        // disable UI
        if (btnSave != null) btnSave.setDisable(true);
        if (progressSave != null) { progressSave.setVisible(true); progressSave.setManaged(true); }

        Task<Boolean> background = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    return task.run();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    return false;
                }
            }
        };

        background.setOnSucceeded(evt -> {
            boolean ok = background.getValue();
            if (ok) {
                lblMessage.setStyle("-fx-text-fill: green;");
                lblMessage.setText(successMsg);
                // navigate back after a tiny delay to let user see message (optional)
                Platform.runLater(() -> {
                    currentProfile = null;
                    Stage stage = getStage();
                    if (stage != null) SceneSwitcher.switchTo(stage, "/fxml/student_dashboard.fxml", "Student Dashboard");
                });
            } else {
                lblMessage.setStyle("-fx-text-fill: red;");
                lblMessage.setText(failureMsg);
            }
            // re-enable UI
            if (btnSave != null) btnSave.setDisable(false);
            if (progressSave != null) { progressSave.setVisible(false); progressSave.setManaged(false); }
        });

        background.setOnFailed(evt -> {
            lblMessage.setStyle("-fx-text-fill: red;");
            lblMessage.setText("Unexpected error. See logs.");
            if (btnSave != null) btnSave.setDisable(false);
            if (progressSave != null) { progressSave.setVisible(false); progressSave.setManaged(false); }
        });

        new Thread(background).start();
    }

    // Functional interface to pass DAO operations
    @FunctionalInterface
    private interface DBTask { boolean run() throws Exception; }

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
