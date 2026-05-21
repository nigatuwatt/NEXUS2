package com.nexus.ui.controller;

import com.nexus.NexusContext;
import com.nexus.model.Operator;
import com.nexus.util.SceneNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    @FXML
    private void onSignIn() {
        hideError();
        try {
            Operator op = NexusContext.get().getAuthService()
                    .login(usernameField.getText(), passwordField.getText());
            Stage stage = (Stage) usernameField.getScene().getWindow();
            
            // FIX: Changed "resources/fxml/dashboard.fxml" to "/fxml/dashboard.fxml"
            SceneNavigator.show(stage, "/fxml/dashboard.fxml",
                    "Addis Ababa Nexus — Dashboard", 1200, 800);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onRegister() throws Exception {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        
        // FIX: Changed "resources/fxml/register.fxml" to "/fxml/register.fxml"
        SceneNavigator.show(stage, "/fxml/register.fxml",
                "Addis Ababa Nexus — Register", 480, 400);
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