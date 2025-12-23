package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Client;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.concurrent.CompletableFuture;

public class ClientsController {

    @FXML
    private TableView<Client> clientsTable;
    @FXML
    private TableColumn<Client, Long> colId;
    @FXML
    private TableColumn<Client, String> colName;
    @FXML
    private TableColumn<Client, String> colEmail;
    @FXML
    private TableColumn<Client, String> colPhone;

    @FXML
    private TextField searchField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button addButton;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button refreshButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Button viewOrdersButton;
    @FXML
    private Button themeToggleButton;
    @FXML
    private Button threeDViewButton;

    private final ObservableList<Client> clientList = FXCollections.observableArrayList();
    private FilteredList<Client> filteredList;
    private BackendClient backendClient;
    private Long currentUserId;
    private String currentUserRole;

    @FXML
    public void initialize() {
        // Initialize theme manager
        ThemeManager.initialize();
        
        // Get backend client and user ID from session
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        currentUserRole = session.getCurrentUserRole();
        
        // Initialize theme toggle button
        if (themeToggleButton != null) {
            ThemeManager.updateToggleButton(themeToggleButton);
        }
        
        // Apply theme to current scene
        if (clientsTable != null && clientsTable.getScene() != null) {
            ThemeManager.applyTheme(clientsTable.getScene());
        }
        
        // Hide Add/Edit/Delete buttons for suppliers - only show clients who have ordered
        if ("SUPPLIER".equals(currentUserRole)) {
            if (addButton != null) addButton.setVisible(false);
            if (editButton != null) editButton.setVisible(false);
            if (deleteButton != null) deleteButton.setVisible(false);
        }
        
        // Hide 3D View button for clients - only suppliers can access it
        if (threeDViewButton != null) {
            threeDViewButton.setVisible("SUPPLIER".equals(currentUserRole));
            threeDViewButton.setManaged("SUPPLIER".equals(currentUserRole));
        }

        // Set up table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        // Auto-resize columns
        clientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up filtered list
        filteredList = new FilteredList<>(clientList, p -> true);
        clientsTable.setItems(filteredList);

        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterClients(newText));

        // Load data asynchronously
        loadData();
    }

    private void loadData() {
        statusLabel.setText("Loading clients...");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                String uri;
                // For suppliers, only show clients who have ordered from them
                if ("SUPPLIER".equals(currentUserRole) && currentUserId != null) {
                    uri = "/api/clients/supplier/" + currentUserId;
                } else {
                    // For other roles, show all clients
                    uri = "/api/clients";
                }
                return backendClient.getList(uri, Client.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading clients: " + e.getMessage());
                    statusLabel.setText("Error loading clients.");
                });
                return null;
            }
        }).thenAccept(clients -> {
            if (clients != null) {
                Platform.runLater(() -> {
                    clientList.clear();
                    clientList.addAll(clients);
                    statusLabel.setText("Loaded " + clientList.size() + " clients.");
                });
            }
        });
    }

    private void filterClients(String query) {
        if (query == null || query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredList.setPredicate(p -> 
                (p.getName() != null && p.getName().toLowerCase().contains(lowerQuery)) ||
                (p.getEmail() != null && p.getEmail().toLowerCase().contains(lowerQuery)) ||
                (p.getPhone() != null && p.getPhone().contains(query))
            );
        }
        statusLabel.setText("Showing " + filteredList.size() + " clients.");
    }

    @FXML
    private void addItem() {
        try {
            openClientForm(null);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening add form: " + e.getMessage());
        }
    }

    @FXML
    private void editItem() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a client to edit.");
            return;
        }

        try {
            openClientForm(selected);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening edit form: " + e.getMessage());
        }
    }

    @FXML
    private void deleteItem() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a client to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Client");
        confirmAlert.setContentText("Are you sure you want to delete '" + selected.getName() + "'?");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteClient(selected.getId());
            }
        });
    }

    private void deleteClient(Long clientId) {
        statusLabel.setText("Deleting client...");
        
        CompletableFuture.runAsync(() -> {
            try {
                String uri = "/api/clients/" + clientId + "?userId=" + currentUserId;
                backendClient.delete(uri);
                Platform.runLater(() -> {
                    statusLabel.setText("Client deleted successfully.");
                    loadData();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error deleting client: " + e.getMessage());
                    statusLabel.setText("Error deleting client.");
                });
            }
        });
    }

    @FXML
    private void refresh() {
        loadData();
    }

    @FXML
    private void toggleTheme() {
        ThemeManager.toggleTheme();
        if (themeToggleButton != null) {
            ThemeManager.updateToggleButton(themeToggleButton);
        }
        if (clientsTable != null && clientsTable.getScene() != null) {
            ThemeManager.applyTheme(clientsTable.getScene());
        }
    }

    private void openClientForm(Client client) throws IOException {
        URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/client-form.fxml");
        if (fxmlUrl == null) {
            throw new IOException("Cannot find client-form.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        // Get the controller and set client if editing
        ClientFormController controller = loader.getController();
        if (client != null) {
            controller.setClient(client);
            controller.setEditMode(true);
        }
        controller.setParentController(this);

        Scene scene = new Scene(root, 450, 400);
        
        // Apply CSS styles
        URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage stage = new Stage();
        stage.setTitle(client == null ? "Add Client" : "Edit Client");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }

    public void onClientSaved() {
        loadData();
    }

    @FXML
    private void onLogout(javafx.event.ActionEvent event) {
        SessionManager.getInstance().clearSession();
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo/fxml/login-view.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);

            // Apply CSS styles
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            Stage loginStage = new Stage();
            loginStage.setScene(scene);
            loginStage.sizeToScene();
            loginStage.setTitle("Harvest – Login");
            loginStage.show();

            // Close current window
            Stage currentStage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            currentStage.close();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Failed to log out: " + e.getMessage());
        }
    }

    // Navigation methods
    @FXML
    private void navigateToClients() {
        // Already on clients view
    }

    @FXML
    private void navigateToProducts() {
        navigateToView("/com/example/demo/fxml/products-view.fxml", "Products Dashboard", 950, 600);
    }

    @FXML
    private void navigateToInvoices() {
        navigateToView("/com/example/demo/fxml/invoices-view.fxml", "Invoices Dashboard", 950, 600);
    }

    @FXML
    private void navigateToOrders() {
        navigateToView("/com/example/demo/fxml/orders-view.fxml", "Orders Dashboard", 950, 600);
    }

    @FXML
    private void navigateToQuotations() {
        navigateToView("/com/example/demo/fxml/quotations-view.fxml", "Quotations Dashboard", 950, 600);
    }

    @FXML
    private void navigateTo3DVisualization() {
        navigateToView("/com/example/demo/fxml/3d-visualization-view.fxml", "3D Visualization", 1200, 700);
    }

    @FXML
    private void navigateToAuditLogs() {
        // Audit logs only available for suppliers, not in clients panel
        // This method is kept for compatibility but should not be called
    }
    
    @FXML
    private void viewClientOrders() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a client to view their orders.");
            return;
        }
        
        // Navigate to orders view filtered by this client
        try {
            navigateToView("/com/example/demo/fxml/orders-view.fxml", "Orders Dashboard", 950, 600);
            // Note: The orders view will need to be updated to support client filtering
            // For now, we navigate to orders and the user can filter manually
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error navigating to orders: " + e.getMessage());
        }
    }

    private void navigateToView(String fxmlPath, String title, int width, int height) {
        try {
            Stage currentStage = (Stage) logoutButton.getScene().getWindow();
            
            // Save current window dimensions
            double currentWidth = currentStage.getWidth();
            double currentHeight = currentStage.getHeight();
            boolean wasMaximized = currentStage.isMaximized();
            
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("Cannot find FXML file: " + fxmlPath);
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            // Use saved dimensions or provided defaults
            double newWidth = currentWidth > 0 ? currentWidth : width;
            double newHeight = currentHeight > 0 ? currentHeight : height;
            
            Scene scene = new Scene(root, newWidth, newHeight);
            
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            // Apply theme
            ThemeManager.applyTheme(scene);
            
            currentStage.setScene(scene);
            currentStage.setTitle("HARVEST - " + title);
            
            // Restore maximized state if it was maximized
            if (wasMaximized) {
                currentStage.setMaximized(true);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error navigating to view: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
