package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Client;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

public class ClientFormController {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    @FXML
    private TextField nameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private Client client;
    private boolean isEditMode = false;
    private ClientsController parentController;
    private BackendClient backendClient;
    private Long currentUserId;

    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
    }

    public void setClient(Client client) {
        this.client = client;
        if (client != null) {
            nameField.setText(client.getName() != null ? client.getName() : "");
            emailField.setText(client.getEmail() != null ? client.getEmail() : "");
            phoneField.setText(client.getPhone() != null ? client.getPhone() : "");
        }
    }

    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
    }

    public void setParentController(ClientsController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void save() {
        // Validate inputs
        if (emailField.getText() == null || emailField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Email is required.");
            return;
        }

        String email = emailField.getText().trim();
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showAlert(Alert.AlertType.WARNING, "Please enter a valid email address.");
            return;
        }

        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Name is required.");
            return;
        }

        // Create or update client
        Client clientToSave;
        if (isEditMode && client != null) {
            clientToSave = client;
        } else {
            clientToSave = new Client();
        }

        clientToSave.setEmail(email);
        clientToSave.setName(nameField.getText().trim());
        clientToSave.setPhone(phoneField.getText() != null ? phoneField.getText().trim() : null);

        saveButton.setDisable(true);
        saveButton.setText("Saving...");

        CompletableFuture.runAsync(() -> {
            try {
                Client saved;
                if (isEditMode && client != null) {
                    String uri = "/api/clients/" + client.getId() + "?userId=" + currentUserId;
                    saved = backendClient.put(uri, clientToSave, Client.class);
                } else {
                    String uri = "/api/clients?userId=" + currentUserId;
                    saved = backendClient.post(uri, clientToSave, Client.class);
                }

                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save");
                    
                    if (parentController != null) {
                        parentController.onClientSaved();
                    }
                    
                    // Close the form
                    Stage stage = (Stage) saveButton.getScene().getWindow();
                    stage.close();
                    
                    showAlert(Alert.AlertType.INFORMATION, "Client saved successfully.");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save");
                    showAlert(Alert.AlertType.ERROR, "Error saving client: " + e.getMessage());
                });
            }
        });
    }

    @FXML
    private void cancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

