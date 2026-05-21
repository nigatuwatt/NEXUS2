package com.nexus.ui.controller;

import com.nexus.NexusContext;
import com.nexus.util.SceneNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController {
    @FXML
    private TextField displayNameField;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmField;
    @FXML
    private Label errorLabel;

    @FXML
    private void onRegister() {
        hideError();
        if (!passwordField.getText().equals(confirmField.getText())) {
            showError("Passwords do not match.");
            return;
        }
        try {
            NexusContext.get().getAuthService().register(
                    usernameField.getText(),
                    passwordField.getText(),
                    displayNameField.getText());
            Stage stage = (Stage) usernameField.getScene().getWindow();
            SceneNavigator.show(stage, "resources/fxml/login.fxml",
                    "Addis Ababa Nexus — Sign In", 480, 360);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onBack() throws Exception {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        SceneNavigator.show(stage, "resources/fxml/login.fxml",
                "Addis Ababa Nexus — Sign In", 480, 360);
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
