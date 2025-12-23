package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.model.Client;
import com.example.demo.model.RegisterRequest;
import com.example.demo.model.Supplier;
import com.example.demo.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

public class RegisterController {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ChoiceBox<String> roleChoice;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField addressField;

    @FXML
    private javafx.scene.layout.VBox phoneContainer;

    @FXML
    private javafx.scene.layout.VBox addressContainer;

    @FXML
    private Button createAccountButton;

    @FXML
    private Hyperlink signInLink;

    private final BackendClient backendClient = new BackendClient();

    @FXML
    public void initialize() {
        // Set up role choices
        roleChoice.getItems().addAll("CLIENT", "SUPPLIER");
        roleChoice.setValue("CLIENT");
        
        // Show/hide phone and address fields based on role
        roleChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean isSupplier = "SUPPLIER".equals(newVal);
            if (phoneContainer != null) {
                phoneContainer.setVisible(isSupplier);
                phoneContainer.setManaged(isSupplier);
            }
            if (addressContainer != null) {
                addressContainer.setVisible(isSupplier);
                addressContainer.setManaged(isSupplier);
            }
        });
    }

    @FXML
    protected void onCreateAccount() {
        String fullName = fullNameField.getText() != null ? fullNameField.getText().trim() : "";
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";
        String role = roleChoice.getValue();

        // Validate input
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all fields");
            return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showAlert(Alert.AlertType.WARNING, "Please enter a valid email address");
            return;
        }

        if (password.length() < 6) {
            showAlert(Alert.AlertType.WARNING, "Password must be at least 6 characters long");
            return;
        }

        createAccountButton.setDisable(true);
        createAccountButton.setText("Creating Account...");

        // Register asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                // Step 1: Create User
                User user = new User();
                user.setEmail(email);
                user.setFullName(fullName);
                user.setPassword(password);
                user.setRole(role);
                user.setActive(true);

                // Create user - using userId=0 for self-registration
                User createdUser = backendClient.post("/api/users?userId=0", user, User.class);

                // Step 2: Create Client or Supplier based on role
                if ("CLIENT".equalsIgnoreCase(role)) {
                    Client client = new Client();
                    client.setEmail(email);
                    client.setName(fullName);
                    // Phone can be null initially
                    
                    backendClient.post("/api/clients?userId=" + createdUser.getId(), client, Client.class);
                } else if ("SUPPLIER".equalsIgnoreCase(role)) {
                    Supplier supplier = new Supplier();
                    supplier.setName(fullName);
                    supplier.setEmail(email);
                    supplier.setActive(true);
                    
                    // Set phone and address if provided
                    String phone = phoneField.getText() != null ? phoneField.getText().trim() : null;
                    String address = addressField.getText() != null ? addressField.getText().trim() : null;
                    if (phone != null && !phone.isEmpty()) {
                        supplier.setPhone(phone);
                    }
                    if (address != null && !address.isEmpty()) {
                        supplier.setAddress(address);
                    }
                    
                    backendClient.post("/api/suppliers?userId=" + createdUser.getId(), supplier, Supplier.class);
                }

                Platform.runLater(() -> {
                    createAccountButton.setDisable(false);
                    createAccountButton.setText("Create Account");
                    
                    showAlert(Alert.AlertType.INFORMATION,
                            "Account created successfully! You can now log in.");
                    
                    openLoginView();
                    ((Stage) createAccountButton.getScene().getWindow()).close();
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    createAccountButton.setDisable(false);
                    createAccountButton.setText("Create Account");
                    String errorMessage = e.getMessage();
                    if (errorMessage != null && errorMessage.contains("already exists")) {
                        showAlert(Alert.AlertType.ERROR, "Registration failed: Email already exists");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Registration failed: " + errorMessage);
                    }
                });
            }
        });
    }

    @FXML
    protected void onSignIn() {
        openLoginView();
        ((Stage) signInLink.getScene().getWindow()).close();
    }

    // Open login screen
    private void openLoginView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo/fxml/login-view.fxml"));
            Scene scene = new Scene(loader.load(), 460, 420);

            // Apply CSS styles - fix the path
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            // Apply theme (but login screen stays orange)
            ThemeManager.applyTheme(scene);

            Stage stage = new Stage();
            stage.setTitle("Harvest – Login");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Cannot open login: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type, message, ButtonType.OK);
            alert.setHeaderText(null);
            alert.showAndWait();
        });
    }
}
