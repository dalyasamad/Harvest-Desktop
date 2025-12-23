package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Quotation;
import com.example.demo.model.QuotationStatus;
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
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

public class QuotationsController {

    @FXML
    private TableView<Quotation> quotationsTable;
    @FXML
    private TableColumn<Quotation, Long> colId;
    @FXML
    private TableColumn<Quotation, String> colQuoteNumber;
    @FXML
    private TableColumn<Quotation, String> colStatus;
    @FXML
    private TableColumn<Quotation, String> colValidUntil;
    @FXML
    private TableColumn<Quotation, String> colSubtotal;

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
    private Button themeToggleButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Button threeDViewButton;

    private final ObservableList<Quotation> quotationList = FXCollections.observableArrayList();
    private FilteredList<Quotation> filteredList;
    private BackendClient backendClient;
    private Long currentUserId;
    private String currentUserRole;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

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
        if (quotationsTable != null && quotationsTable.getScene() != null) {
            ThemeManager.applyTheme(quotationsTable.getScene());
        }

        // Hide 3D View button for clients - only suppliers can access it
        if (threeDViewButton != null) {
            threeDViewButton.setVisible("SUPPLIER".equals(currentUserRole));
            threeDViewButton.setManaged("SUPPLIER".equals(currentUserRole));
        }

        // Set up table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colQuoteNumber.setCellValueFactory(new PropertyValueFactory<>("quoteNumber"));
        colStatus.setCellValueFactory(cellData -> {
            Quotation quotation = cellData.getValue();
            QuotationStatus status = quotation.getStatus();
            return new javafx.beans.property.SimpleStringProperty(status != null ? status.name() : "N/A");
        });
        colValidUntil.setCellValueFactory(cellData -> {
            Quotation quotation = cellData.getValue();
            String dateStr = quotation.getValidUntil() != null ? quotation.getValidUntil().format(DATE_FORMATTER) : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });
        colSubtotal.setCellValueFactory(cellData -> {
            Quotation quotation = cellData.getValue();
            java.math.BigDecimal subtotal = quotation.getSubtotal();
            if (subtotal == null || subtotal.compareTo(java.math.BigDecimal.ZERO) == 0) {
                return new javafx.beans.property.SimpleStringProperty("N/A");
            }
            return new javafx.beans.property.SimpleStringProperty("$" + subtotal.toString());
        });

        // Auto-resize columns
        quotationsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up filtered list
        filteredList = new FilteredList<>(quotationList, p -> true);
        quotationsTable.setItems(filteredList);

        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterQuotations(newText));

        // Load data asynchronously from backend
        loadData();
    }

    private void loadData() {
        statusLabel.setText("Loading quotations...");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                String uri;
                // If supplier, filter by supplier user ID for privacy
                if ("SUPPLIER".equals(currentUserRole) && currentUserId != null) {
                    uri = "/api/quotations/supplier/" + currentUserId;
                } else if ("CLIENT".equals(currentUserRole)) {
                    // For clients, show ALL available quotations from all suppliers
                    // Acceptance status is client-specific and shown per quotation
                    uri = "/api/quotations/available";
                } else {
                    uri = "/api/quotations";
                }
                return backendClient.getList(uri, Quotation.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading quotations: " + e.getMessage());
                    statusLabel.setText("Error loading quotations.");
                });
                return null;
            }
        }).thenAccept(quotations -> {
            if (quotations != null) {
                Platform.runLater(() -> {
                    quotationList.clear();
                    quotationList.addAll(quotations);
                    statusLabel.setText("Loaded " + quotationList.size() + " quotations.");
                });
            }
        });
    }

    private void filterQuotations(String query) {
        if (query == null || query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredList.setPredicate(p -> {
                String quoteNumber = p.getQuoteNumber();
                QuotationStatus status = p.getStatus();
                return (quoteNumber != null && quoteNumber.toLowerCase().contains(lowerQuery)) ||
                       (status != null && status.name().toLowerCase().contains(lowerQuery)) ||
                       (p.getId() != null && p.getId().toString().contains(query));
            });
        }
        statusLabel.setText("Showing " + filteredList.size() + " quotations.");
    }

    @FXML
    private void addItem() {
        try {
            openQuotationForm(null);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening add form: " + e.getMessage());
        }
    }

    @FXML
    private void editItem() {
        Quotation selected = quotationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a quotation to edit.");
            return;
        }

        try {
            openQuotationForm(selected);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening edit form: " + e.getMessage());
        }
    }

    @FXML
    private void deleteItem() {
        Quotation selected = quotationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a quotation to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Quotation");
        confirmAlert.setContentText("Are you sure you want to delete quotation '" + selected.getQuoteNumber() + "'?");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteQuotation(selected.getId());
            }
        });
    }

    private void deleteQuotation(Long quotationId) {
        statusLabel.setText("Deleting quotation...");
        
        CompletableFuture.runAsync(() -> {
            try {
                String uri = "/api/quotations/" + quotationId + "?userId=" + currentUserId;
                backendClient.delete(uri);
                Platform.runLater(() -> {
                    statusLabel.setText("Quotation deleted successfully.");
                    loadData();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error deleting quotation: " + e.getMessage());
                    statusLabel.setText("Error deleting quotation.");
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
        if (quotationsTable != null && quotationsTable.getScene() != null) {
            ThemeManager.applyTheme(quotationsTable.getScene());
        }
    }


    private void openQuotationForm(Quotation quotation) throws IOException {
        URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/quotation-form.fxml");
        if (fxmlUrl == null) {
            throw new IOException("Cannot find quotation-form.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        // Get the controller and set quotation if editing
        QuotationFormController controller = loader.getController();
        if (quotation != null) {
            controller.setQuotation(quotation);
            controller.setEditMode(true);
        }
        controller.setParentController(this);

        Scene scene = new Scene(root, 800, 700);
        
        // Apply CSS styles
        URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage stage = new Stage();
        stage.setTitle(quotation == null ? "Add Quotation" : "Edit Quotation");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }

    public void onQuotationSaved() {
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
        // Already on quotations view
    }

    @FXML
    private void navigateTo3DVisualization() {
        navigateToView("/com/example/demo/fxml/3d-visualization-view.fxml", "3D Visualization", 1200, 700);
    }

    @FXML
    private void navigateToAuditLogs() {
        // Audit logs feature removed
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
