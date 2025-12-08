package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.StudentDAO;
import com.university.portal.studentportal.database.UserDAO;
import com.university.portal.studentportal.models.Student;
import com.university.portal.studentportal.utils.SceneSwitcher;
import com.university.portal.studentportal.utils.ValidationUtil;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddEditStudentController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtDepartment;
    @FXML private TextField txtPhone;
    @FXML private TextField txtYear;
    @FXML private TextArea txtAddress;
    @FXML private Label lblMessage;

    @FXML private Button btnSave;               // <- new fx:id in FXML
    @FXML private ProgressIndicator progressSave; // <- new fx:id in FXML

    private final StudentDAO studentDAO = new StudentDAO();
    private final UserDAO userDAO = new UserDAO();

    private static Student editingStudent = null;

    public static void setEditingStudent(Student s) { editingStudent = s; }

    @FXML
    public void initialize() {
        lblMessage.setText("");
        lblMessage.setStyle("-fx-text-fill: red;");
        if (editingStudent != null) {
            txtUsername.setText("");
            txtUsername.setDisable(true);
            txtPassword.setDisable(true);
            txtFullName.setText(nullSafe(editingStudent.getFullName()));
            txtEmail.setText(nullSafe(editingStudent.getEmail()));
            txtDepartment.setText(nullSafe(editingStudent.getDepartment()));
            txtPhone.setText(nullSafe(editingStudent.getPhone()));
            txtYear.setText(editingStudent.getYear() == null ? "" : editingStudent.getYear().toString());
            txtAddress.setText(nullSafe(editingStudent.getAddress()));
        } else {
            txtUsername.setDisable(false);
            txtPassword.setDisable(false);
            txtUsername.setText("");
            txtPassword.setText("");
            txtFullName.setText("");
            txtEmail.setText("");
            txtDepartment.setText("");
            txtPhone.setText("");
            txtYear.setText("");
            txtAddress.setText("");
        }

        // ensure progress is hidden initially
        if (progressSave != null) {
            progressSave.setVisible(false);
            progressSave.setManaged(false);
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

        if (editingStudent == null) {
            // New student - username & password required
            String username = safeTrim(txtUsername.getText());
            String password = txtPassword.getText();

            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                lblMessage.setText("Username and password are required.");
                return;
            }

            // Check duplicate username
            try {
                if (userDAO.existsUsername(username)) {
                    lblMessage.setText("Username already exists. Choose another.");
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
                lblMessage.setText("Error checking username. See logs.");
                return;
            }

            // Prepare Student
            Student s = new Student();
            s.setFullName(fullName);
            s.setEmail(email);
            s.setDepartment(safeTrim(txtDepartment.getText()));
            s.setPhone(phone);
            s.setAddress(safeTrim(txtAddress.getText()));
            s.setYear(yearText == null || yearText.isBlank() ? null : Integer.parseInt(yearText));

            // Run DB operation in background
            runBackgroundSave(() -> studentDAO.addStudentWithUser(username, password, s),
                    "Student added successfully.", "Failed to add student. Check logs.");
        } else {
            // Update existing student (profile only)
            editingStudent.setFullName(fullName);
            editingStudent.setEmail(email);
            editingStudent.setDepartment(safeTrim(txtDepartment.getText()));
            editingStudent.setPhone(phone);
            editingStudent.setAddress(safeTrim(txtAddress.getText()));
            editingStudent.setYear(yearText == null || yearText.isBlank() ? null : Integer.parseInt(yearText));

            runBackgroundSave(() -> studentDAO.updateStudentProfile(editingStudent),
                    "Student updated successfully.", "Failed to update student. Check logs.");
        }
    }

    @FXML
    private void handleCancel() {
        editingStudent = null;
        Stage stage = (Stage) txtFullName.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/admin_manage_students.fxml", "Manage Students");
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
                // Navigate back after a tiny delay to let user see message (optional)
                Platform.runLater(() -> {
                    editingStudent = null;
                    Stage stage = (Stage) txtFullName.getScene().getWindow();
                    SceneSwitcher.switchTo(stage, "/fxml/admin_manage_students.fxml", "Manage Students");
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

    // Helpers
    private static String nullSafe(String s) { return s == null ? "" : s; }
    private static String safeTrim(String s) { return s == null ? null : s.trim(); }
}
