package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Invoice;
import com.example.demo.model.InvoiceStatus;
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

public class InvoicesController {

    @FXML
    private TableView<Invoice> invoicesTable;
    @FXML
    private TableColumn<Invoice, Long> colId;
    @FXML
    private TableColumn<Invoice, String> colClientName;
    @FXML
    private TableColumn<Invoice, String> colStatus;
    @FXML
    private TableColumn<Invoice, String> colIssueDate;
    @FXML
    private TableColumn<Invoice, String> colDueDate;
    @FXML
    private TableColumn<Invoice, Number> colSubtotal;
    @FXML
    private TableColumn<Invoice, Number> colAmountPaid;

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
    private Button themeToggleButton;
    @FXML
    private Button threeDViewButton;

    private final ObservableList<Invoice> invoiceList = FXCollections.observableArrayList();
    private FilteredList<Invoice> filteredList;
    private BackendClient backendClient;
    private Long currentUserId;
    private String currentUserRole;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    public void initialize() {
        // Initialize theme manager
        ThemeManager.initialize();
        
        // Initialize theme toggle button
        if (themeToggleButton != null) {
            ThemeManager.updateToggleButton(themeToggleButton);
        }
        
        // Apply theme to current scene
        if (invoicesTable != null && invoicesTable.getScene() != null) {
            ThemeManager.applyTheme(invoicesTable.getScene());
        }
        // Get backend client and user ID from session
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        currentUserRole = session.getCurrentUserRole();

        // Hide 3D View button for clients - only suppliers can access it
        if (threeDViewButton != null) {
            threeDViewButton.setVisible("SUPPLIER".equals(currentUserRole));
            threeDViewButton.setManaged("SUPPLIER".equals(currentUserRole));
        }

        // Set up table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClientName.setCellValueFactory(cellData -> {
            Invoice invoice = cellData.getValue();
            String name = invoice.getClientName();
            return new javafx.beans.property.SimpleStringProperty(name != null ? name : "N/A");
        });
        colStatus.setCellValueFactory(cellData -> {
            Invoice invoice = cellData.getValue();
            InvoiceStatus status = invoice.getStatus();
            return new javafx.beans.property.SimpleStringProperty(status != null ? status.name() : "N/A");
        });
        colIssueDate.setCellValueFactory(cellData -> {
            Invoice invoice = cellData.getValue();
            String dateStr = invoice.getIssueDate() != null ? invoice.getIssueDate().format(DATE_FORMATTER) : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });
        colDueDate.setCellValueFactory(cellData -> {
            Invoice invoice = cellData.getValue();
            String dateStr = invoice.getDueDate() != null ? invoice.getDueDate().format(DATE_FORMATTER) : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colAmountPaid.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));

        // Auto-resize columns
        invoicesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up filtered list
        filteredList = new FilteredList<>(invoiceList, p -> true);
        invoicesTable.setItems(filteredList);

        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterInvoices(newText));

        // Hide Add/Edit/Delete buttons - invoices are auto-generated and read-only
        if (addButton != null) {
            addButton.setVisible(false);
            addButton.setManaged(false);
        }
        if (editButton != null) {
            editButton.setVisible(false);
            editButton.setManaged(false);
        }
        if (deleteButton != null) {
            deleteButton.setVisible(false);
            deleteButton.setManaged(false);
        }

        // Load data asynchronously
        loadData();
    }

    private void loadData() {
        statusLabel.setText("Loading invoices...");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                String uri;
                // If supplier, filter by supplier user ID for privacy
                if ("SUPPLIER".equals(currentUserRole) && currentUserId != null) {
                    uri = "/api/invoices/supplier/" + currentUserId;
                } else {
                    uri = "/api/invoices";
                }
                return backendClient.getList(uri, Invoice.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading invoices: " + e.getMessage());
                    statusLabel.setText("Error loading invoices.");
                });
                return null;
            }
        }).thenAccept(invoices -> {
            if (invoices != null) {
                Platform.runLater(() -> {
                    invoiceList.clear();
                    invoiceList.addAll(invoices);
                    statusLabel.setText("Loaded " + invoiceList.size() + " invoices.");
                });
            }
        });
    }

    private void filterInvoices(String query) {
        if (query == null || query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredList.setPredicate(p -> {
                String clientName = p.getClientName();
                InvoiceStatus status = p.getStatus();
                return (clientName != null && clientName.toLowerCase().contains(lowerQuery)) ||
                       (status != null && status.name().toLowerCase().contains(lowerQuery)) ||
                       (p.getId() != null && p.getId().toString().contains(query));
            });
        }
        statusLabel.setText("Showing " + filteredList.size() + " invoices.");
    }

    @FXML
    private void addItem() {
        try {
            openInvoiceForm(null);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening add form: " + e.getMessage());
        }
    }


    private void deleteInvoice(Long invoiceId) {
        statusLabel.setText("Deleting invoice...");
        
        CompletableFuture.runAsync(() -> {
            try {
                String uri = "/api/invoices/" + invoiceId + "?userId=" + currentUserId;
                backendClient.delete(uri);
                Platform.runLater(() -> {
                    statusLabel.setText("Invoice deleted successfully.");
                    loadData();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error deleting invoice: " + e.getMessage());
                    statusLabel.setText("Error deleting invoice.");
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
        if (invoicesTable != null && invoicesTable.getScene() != null) {
            ThemeManager.applyTheme(invoicesTable.getScene());
        }
    }

    private void openInvoiceForm(Invoice invoice) throws IOException {
        URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/invoice-form.fxml");
        if (fxmlUrl == null) {
            throw new IOException("Cannot find invoice-form.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        // Get the controller and set invoice if editing
        InvoiceFormController controller = loader.getController();
        if (invoice != null) {
            controller.setInvoice(invoice);
            controller.setEditMode(true);
        }
        controller.setParentController(this);

        Scene scene = new Scene(root, 600, 550);
        
        // Apply CSS styles
        URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage stage = new Stage();
        stage.setTitle(invoice == null ? "Add Invoice" : "Edit Invoice");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }

    public void onInvoiceSaved() {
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
        // Already on invoices view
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

