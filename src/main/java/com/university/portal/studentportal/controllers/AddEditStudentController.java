package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.StudentDAO;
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

    // Simple static holder for passing a student to edit (not thread-safe; OK for single-user desktop app)
    private static Student editingStudent = null;

    public static void setEditingStudent(Student s) {
        editingStudent = s;
    }

    @FXML
    public void initialize() {
        lblMessage.setText("");
        if (editingStudent != null) {
            // Populate fields for editing. Username/password are not editable here (skip user update).
            txtUsername.setText(""); txtUsername.setDisable(true);
            txtPassword.setDisable(true);

            txtFullName.setText(editingStudent.getFullName());
            txtEmail.setText(editingStudent.getEmail());
            txtDepartment.setText(editingStudent.getDepartment());
            txtPhone.setText(editingStudent.getPhone());
            txtYear.setText(editingStudent.getYear() == null ? "" : editingStudent.getYear().toString());
            txtAddress.setText(editingStudent.getAddress());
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
        // Basic validation
        String fullName = txtFullName.getText();
        String email = txtEmail.getText();
        if (fullName == null || fullName.isBlank()) {
            lblMessage.setText("Full name is required.");
            return;
        }

        if (editingStudent == null) {
            // Adding new student: username & password required
            String username = txtUsername.getText();
            String password = txtPassword.getText();
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                lblMessage.setText("Username and password are required for new student.");
                return;
            }

            Student s = new Student();
            s.setFullName(fullName);
            s.setEmail(email);
            s.setDepartment(txtDepartment.getText());
            s.setPhone(txtPhone.getText());
            s.setAddress(txtAddress.getText());
            try {
                s.setYear(txtYear.getText() == null || txtYear.getText().isBlank() ? null : Integer.parseInt(txtYear.getText()));
            } catch (NumberFormatException e) {
                lblMessage.setText("Year must be a number.");
                return;
            }

            boolean ok = studentDAO.addStudentWithUser(username, password, s);
            if (ok) {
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
            editingStudent.setDepartment(txtDepartment.getText());
            editingStudent.setPhone(txtPhone.getText());
            editingStudent.setAddress(txtAddress.getText());
            try {
                editingStudent.setYear(txtYear.getText() == null || txtYear.getText().isBlank() ? null : Integer.parseInt(txtYear.getText()));
            } catch (NumberFormatException e) {
                lblMessage.setText("Year must be a number.");
                return;
            }

            boolean ok = studentDAO.updateStudentProfile(editingStudent);
            if (ok) {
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
}
