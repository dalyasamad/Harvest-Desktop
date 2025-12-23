package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.AuditLog;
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
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AuditLogsController {

    @FXML
    private TableView<AuditLog> auditLogsTable;
    @FXML
    private TableColumn<AuditLog, Long> colId;
    @FXML
    private TableColumn<AuditLog, String> colUser;
    @FXML
    private TableColumn<AuditLog, String> colEntityName;
    @FXML
    private TableColumn<AuditLog, Long> colEntityId;
    @FXML
    private TableColumn<AuditLog, String> colAction;
    @FXML
    private TableColumn<AuditLog, String> colDescription;
    @FXML
    private TableColumn<AuditLog, String> colCreatedAt;

    @FXML
    private TextField searchField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button refreshButton;
    @FXML
    private Button logoutButton;

    private final ObservableList<AuditLog> auditLogList = FXCollections.observableArrayList();
    private FilteredList<AuditLog> filteredList;
    private BackendClient backendClient;
    private Long currentUserId;
    private String currentUserRole;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @FXML
    public void initialize() {
        // Get backend client and user ID from session
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        currentUserRole = session.getCurrentUserRole();

        // Set up table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUser.setCellValueFactory(cellData -> {
            AuditLog log = cellData.getValue();
            String userName = log.getUserFullName();
            return new javafx.beans.property.SimpleStringProperty(userName != null ? userName : "System");
        });
        colEntityName.setCellValueFactory(new PropertyValueFactory<>("entityName"));
        colEntityId.setCellValueFactory(new PropertyValueFactory<>("entityId"));
        colAction.setCellValueFactory(new PropertyValueFactory<>("action"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCreatedAt.setCellValueFactory(cellData -> {
            AuditLog log = cellData.getValue();
            String dateStr = log.getCreatedAt() != null ? log.getCreatedAt().format(DATE_TIME_FORMATTER) : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });

        // Auto-resize columns
        auditLogsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up filtered list
        filteredList = new FilteredList<>(auditLogList, p -> true);
        auditLogsTable.setItems(filteredList);

        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterAuditLogs(newText));

        // Load data asynchronously from backend
        loadData();
    }

    private void loadData() {
        statusLabel.setText("Loading audit logs...");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                // Get audit logs for the current user only (proper permissions)
                if (currentUserId == null) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "User ID is not available. Cannot load audit logs.");
                        statusLabel.setText("Error: User ID not available.");
                    });
                    return null;
                }
                String uri = "/api/audit/user/" + currentUserId;
                return backendClient.getList(uri, AuditLog.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading audit logs: " + e.getMessage());
                    statusLabel.setText("Error loading audit logs.");
                });
                return null;
            }
        }).thenAccept(logs -> {
            if (logs != null) {
                Platform.runLater(() -> {
                    auditLogList.clear();
                    auditLogList.addAll(logs);
                    statusLabel.setText("Loaded " + auditLogList.size() + " audit log entries.");
                });
            }
        });
    }

    private void filterAuditLogs(String query) {
        if (query == null || query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredList.setPredicate(p -> {
                String entityName = p.getEntityName();
                String action = p.getAction();
                String description = p.getDescription();
                String userName = p.getUserFullName();
                
                return (entityName != null && entityName.toLowerCase().contains(lowerQuery)) ||
                       (action != null && action.toLowerCase().contains(lowerQuery)) ||
                       (description != null && description.toLowerCase().contains(lowerQuery)) ||
                       (userName != null && userName.toLowerCase().contains(lowerQuery)) ||
                       String.valueOf(p.getEntityId()).contains(lowerQuery) ||
                       String.valueOf(p.getId()).contains(lowerQuery);
            });
        }
    }

    @FXML
    private void refresh() {
        loadData();
    }

    @FXML
    private void onLogout() {
        SessionManager.getInstance().clearSession();
        try {
            Stage currentStage = (Stage) logoutButton.getScene().getWindow();
            
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/login-view.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find login-view.fxml");
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            Scene scene = new Scene(root);
            
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            currentStage.setScene(scene);
            currentStage.setTitle("Harvest – Login");
            currentStage.sizeToScene();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error navigating to login: " + e.getMessage());
        }
    }

    // Navigation methods
    @FXML
    private void navigateToClients() {
        navigateToView("/com/example/demo/fxml/clients-view.fxml", "Clients Dashboard", 950, 600);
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
    private void navigateToAuditLogs() {
        // Already on audit logs page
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

