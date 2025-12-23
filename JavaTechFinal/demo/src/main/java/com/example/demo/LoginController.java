package com.example.demo;

import com.example.demo.api.AuthClient;
import com.example.demo.model.AuthResponse;
import com.example.demo.model.LoginRequest;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    private final AuthClient authClient = new AuthClient();

    @FXML
    protected void onLogin(ActionEvent event) {
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        // Validate input
        if (email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please enter both email and password");
            return;
        }

        try {
            // Attempt login
            LoginRequest req = new LoginRequest(email, password);
            AuthResponse resp = authClient.login(req);
            System.out.println("Login response: " + resp);
            openMainAs(resp);

        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Login failed: " + ex.getMessage());
        }
    }

    @FXML
    protected void onRegister(ActionEvent event) {
        try {
            // Load registration form
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/register-view.fxml");
            if (fxmlUrl == null) {
                showAlert(Alert.AlertType.ERROR, "Cannot find register-view.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Scene scene = new Scene(loader.load(), 460, 620);

            // Apply CSS styles
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            scene.getStylesheets().add(cssUrl.toExternalForm());

            Stage stage = new Stage();
            stage.setTitle("Harvest - Register");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Failed to open registration form: " + e.getMessage());
        }
    }

    // Open main dashboard based on user role
    private void openMainAs(AuthResponse authResponse) {
        try {
            Scene scene;
            String role = authResponse.getRole().toUpperCase();

            // Load different views based on role
            if (role.equals("SUPPLIER")) {
                FXMLLoader loader = getLoader("/com/example/demo/fxml/clients-view.fxml");
                scene = new Scene(loader.load(), 950, 600);
            } else if (role.equals("CLIENT")) {
                FXMLLoader loader = getLoader("/com/example/demo/fxml/suppliers-view.fxml");
                scene = new Scene(loader.load(), 950, 600);
            } else {
                throw new IllegalArgumentException("Invalid user role: " + role);
            }

            // Apply CSS styles
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());
            
            // Apply theme
            ThemeManager.initialize();
            ThemeManager.applyTheme(scene);

            Stage stage = new Stage();
            stage.setTitle("HARVEST - " + (authResponse.getFullName() != null ? authResponse.getFullName() : "Dashboard"));
            stage.setScene(scene);
            stage.show();

            // Close login window
            Stage currentStage = (Stage) loginButton.getScene().getWindow();
            currentStage.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Login failed: " + ex.getMessage());
        }
    }

    // Helper to safely load FXML files
    private FXMLLoader getLoader(String path) throws IOException {
        URL url = getClass().getResource(path);
        if (url == null) throw new IOException("FXML not found: " + path);
        return new FXMLLoader(url);
    }

    // Show alert dialog
    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}