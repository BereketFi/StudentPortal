package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.StudentDAO;
import com.university.portal.studentportal.database.UserDAO;
import com.university.portal.studentportal.models.Student;
import com.university.portal.studentportal.utils.SceneSwitcher;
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

    private final StudentDAO studentDAO = new StudentDAO();
    private final UserDAO userDAO = new UserDAO();

    // Simple static holder for passing a student to edit (not thread-safe; OK for single-user desktop app)
    private static Student editingStudent = null;

    public static void setEditingStudent(Student s) {
        editingStudent = s;
    }

    @FXML
    public void initialize() {
        lblMessage.setText("");
        lblMessage.setStyle("-fx-text-fill: red;");

        if (editingStudent != null) {
            // Populate fields for editing. Username/password are not editable here (skip user update).
            // If you want to display the username, implement a method in UserDAO to fetch username by userId.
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
            // New record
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
    }

    @FXML
    private void handleSave() {
        // Reset message
        lblMessage.setText("");
        lblMessage.setStyle("-fx-text-fill: red;");

        // Basic validation
        String fullName = safeTrim(txtFullName.getText());
        String email = safeTrim(txtEmail.getText());
        if (fullName == null || fullName.isBlank()) {
            lblMessage.setText("Full name is required.");
            return;
        }

        if (editingStudent == null) {
            // Adding new student: username & password required
            String username = safeTrim(txtUsername.getText());
            String password = txtPassword.getText(); // allow spaces in password if desired

            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                lblMessage.setText("Username and password are required for new student.");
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

            Student s = new Student();
            s.setFullName(fullName);
            s.setEmail(email);
            s.setDepartment(safeTrim(txtDepartment.getText()));
            s.setPhone(safeTrim(txtPhone.getText()));
            s.setAddress(safeTrim(txtAddress.getText()));
            try {
                s.setYear(txtYear.getText() == null || txtYear.getText().isBlank() ? null : Integer.parseInt(txtYear.getText().trim()));
            } catch (NumberFormatException e) {
                lblMessage.setText("Year must be a number.");
                return;
            }

            boolean ok = studentDAO.addStudentWithUser(username, password, s);
            if (ok) {
                lblMessage.setStyle("-fx-text-fill: green;");
                lblMessage.setText("Student added successfully.");
                // Clear static holder and go back to manage students
                editingStudent = null;
                Stage stage = (Stage) txtFullName.getScene().getWindow();
                SceneSwitcher.switchTo(stage, "/fxml/admin_manage_students.fxml", "Manage Students");
            } else {
                lblMessage.setText("Failed to add student. Check logs.");
            }
        } else {
            // Editing existing student's profile
            editingStudent.setFullName(fullName);
            editingStudent.setEmail(email);
            editingStudent.setDepartment(safeTrim(txtDepartment.getText()));
            editingStudent.setPhone(safeTrim(txtPhone.getText()));
            editingStudent.setAddress(safeTrim(txtAddress.getText()));
            try {
                editingStudent.setYear(txtYear.getText() == null || txtYear.getText().isBlank() ? null : Integer.parseInt(txtYear.getText().trim()));
            } catch (NumberFormatException e) {
                lblMessage.setText("Year must be a number.");
                return;
            }

            boolean ok = studentDAO.updateStudentProfile(editingStudent);
            if (ok) {
                lblMessage.setStyle("-fx-text-fill: green;");
                lblMessage.setText("Student updated successfully.");
                editingStudent = null;
                Stage stage = (Stage) txtFullName.getScene().getWindow();
                SceneSwitcher.switchTo(stage, "/fxml/admin_manage_students.fxml", "Manage Students");
            } else {
                lblMessage.setText("Failed to update student. Check logs.");
            }
        }
    }

    @FXML
    private void handleCancel() {
        editingStudent = null;
        Stage stage = (Stage) txtFullName.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/admin_manage_students.fxml", "Manage Students");
    }

    // Utility helpers
    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }

    private static String safeTrim(String s) {
        return s == null ? null : s.trim();
    }
}
