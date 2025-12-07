package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.StudentDAO;
import com.university.portal.studentportal.models.Student;
import com.university.portal.studentportal.utils.SceneSwitcher;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class AdminManageStudentsController {

    @FXML private TableView<Student> studentsTable;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colEmail;
    @FXML private TableColumn<Student, String> colDepartment;
    @FXML private TableColumn<Student, String> colPhone;

    private final StudentDAO studentDAO = new StudentDAO();
    private ObservableList<Student> students = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Bind columns to Student getters
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getStudentId()));
        colName.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getFullName()));
        colEmail.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getEmail()));
        colDepartment.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getDepartment()));
        colPhone.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getPhone()));

        loadStudents();
    }

    private void loadStudents() {
        List<Student> list = studentDAO.getAllStudents();
        students.setAll(list);
        studentsTable.setItems(students);
    }

    @FXML
    private void handleAddStudent() {
        Stage stage = (Stage) studentsTable.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/add_edit_student.fxml", "Add Student");
    }

    @FXML
    private void handleEditStudent() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a student", "Please select a student to edit.");
            return;
        }
        // Pass student via a static helper or session (simple approach): set a temporary holder in AddEdit controller class
        AddEditStudentController.setEditingStudent(selected);
        Stage stage = (Stage) studentsTable.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/add_edit_student.fxml", "Edit Student");
    }

    @FXML
    private void handleDeleteStudent() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a student", "Please select a student to delete.");
            return;
        }

        // Ask first confirmation to delete student
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete student: " + selected.getFullName());
        confirm.setContentText("Choose an option:");
        ButtonType btnDeleteOnly = new ButtonType("Delete Profile Only");
        ButtonType btnDeleteUser = new ButtonType("Delete Profile and User");
        ButtonType btnCancel = ButtonType.CANCEL;
        confirm.getButtonTypes().setAll(btnDeleteOnly, btnDeleteUser, btnCancel);

        var opt = confirm.showAndWait();
        if (opt.isEmpty() || opt.get() == btnCancel) return;

        boolean deleteUser = (opt.get() == btnDeleteUser);
        boolean success = studentDAO.deleteStudent(selected.getStudentId(), deleteUser);
        if (success) {
            showAlert("Deleted", "Student deleted successfully.");
            loadStudents();
        } else {
            showAlert("Error", "Could not delete student. Check logs.");
        }
    }

    @FXML
    private void handleBack() {
        Stage stage = (Stage) studentsTable.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setContentText(msg);
        a.showAndWait();
    }
}
