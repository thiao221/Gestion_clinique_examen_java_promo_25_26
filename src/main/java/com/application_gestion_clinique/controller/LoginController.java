package com.application_gestion_clinique.controller;

import com.application_gestion_clinique.service.AuthService;
import com.application_gestion_clinique.util.NavigationUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleLogin(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        // Validation champs vides
        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        // Tentative de connexion
        boolean succes = authService.connecter(email, password);

        if (succes) {
            try {
                NavigationUtil.naviguer(event, "dashboard.fxml");
            } catch (Exception e) {
                showError("Erreur lors du chargement du tableau de bord.");
                e.printStackTrace();
            }
        } else {
            showError("Email ou mot de passe incorrect.");
            passwordField.clear();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}