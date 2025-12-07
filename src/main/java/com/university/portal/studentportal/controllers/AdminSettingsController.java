package com.university.portal.studentportal.controllers;

import com.university.portal.studentportal.database.SettingsDAO;
import com.university.portal.studentportal.utils.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AdminSettingsController {

    private static final String REG_KEY = "student_registration_enabled";

    @FXML private CheckBox cbRegistrationEnabled;
    @FXML private Label lblMessage;

    private final SettingsDAO settingsDAO = new SettingsDAO();

    @FXML
    public void initialize() {
        boolean enabled = settingsDAO.isEnabled(REG_KEY);
        cbRegistrationEnabled.setSelected(enabled);
    }

    @FXML
    private void handleSave() {
        boolean enabled = cbRegistrationEnabled.isSelected();
        boolean ok = settingsDAO.setSetting(REG_KEY, enabled ? "true" : "false");
        if (ok) {
            lblMessage.setText("Settings saved.");
        } else {
            lblMessage.setText("Failed to save settings.");
        }
    }

    @FXML
    private void handleBack() {
        Stage stage = (Stage) cbRegistrationEnabled.getScene().getWindow();
        SceneSwitcher.switchTo(stage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
    }
}
