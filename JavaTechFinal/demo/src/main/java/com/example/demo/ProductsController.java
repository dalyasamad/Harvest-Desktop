package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Product;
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
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ProductsController {

    @FXML
    private TableView<Product> productsTable;
    @FXML
    private TableColumn<Product, Long> colId;
    @FXML
    private TableColumn<Product, String> colName;
    @FXML
    private TableColumn<Product, String> colDescription;
    @FXML
    private TableColumn<Product, String> colUnit;
    @FXML
    private TableColumn<Product, Number> colPrice;
    @FXML
    private TableColumn<Product, Number> colStockQuantity;
    @FXML
    private TableColumn<Product, Boolean> colIsActive;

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

    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private FilteredList<Product> filteredList;
    private BackendClient backendClient;
    private Long currentUserId;

    @FXML
    public void initialize() {
        // Initialize theme manager
        ThemeManager.initialize();
        
        // Get backend client and user ID from session
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        
        // Initialize theme toggle button
        if (themeToggleButton != null) {
            ThemeManager.updateToggleButton(themeToggleButton);
        }
        
        // Apply theme to current scene
        if (productsTable != null && productsTable.getScene() != null) {
            ThemeManager.applyTheme(productsTable.getScene());
        }

        // Hide 3D View button for clients - only suppliers can access it
        if (threeDViewButton != null) {
            String userRole = session.getCurrentUserRole();
            threeDViewButton.setVisible("SUPPLIER".equals(userRole));
            threeDViewButton.setManaged("SUPPLIER".equals(userRole));
        }

        // Set up table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStockQuantity.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        colIsActive.setCellValueFactory(new PropertyValueFactory<>("isActive"));

        // Auto-resize columns
        productsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up filtered list
        filteredList = new FilteredList<>(productList, p -> true);
        productsTable.setItems(filteredList);

        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterProducts(newText));

        // Load data asynchronously
        loadData();
    }

    private void loadData() {
        statusLabel.setText("Loading products...");
        
        // Get supplier ID from user ID, then load products for that supplier
        CompletableFuture.supplyAsync(() -> {
            try {
                // Get supplier by user ID
                com.example.demo.model.Supplier supplier = 
                    backendClient.get("/api/suppliers/by-user/" + currentUserId, com.example.demo.model.Supplier.class);
                return supplier != null ? supplier.getId() : null;
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error finding supplier: " + e.getMessage());
                    statusLabel.setText("Error finding supplier.");
                });
                return null;
            }
        }).thenCompose(supplierId -> {
            if (supplierId == null) {
                return CompletableFuture.completedFuture(null);
            }
            
            // Load products for this supplier
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return backendClient.getList("/api/products/supplier/" + supplierId, Product.class);
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Error loading products: " + e.getMessage());
                        statusLabel.setText("Error loading products.");
                    });
                    return null;
                }
            });
        }).thenAccept(products -> {
            if (products != null) {
                Platform.runLater(() -> {
                    productList.clear();
                    productList.addAll(products);
                    statusLabel.setText("Loaded " + productList.size() + " products.");
                });
            }
        });
    }

    private void filterProducts(String query) {
        if (query == null || query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredList.setPredicate(p -> 
                (p.getName() != null && p.getName().toLowerCase().contains(lowerQuery)) ||
                (p.getDescription() != null && p.getDescription().toLowerCase().contains(lowerQuery)) ||
                (p.getUnit() != null && p.getUnit().toLowerCase().contains(lowerQuery))
            );
        }
        statusLabel.setText("Showing " + filteredList.size() + " products.");
    }

    @FXML
    private void addItem() {
        try {
            openProductForm(null);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening add form: " + e.getMessage());
        }
    }

    @FXML
    private void editItem() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a product to edit.");
            return;
        }

        try {
            openProductForm(selected);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening edit form: " + e.getMessage());
        }
    }

    @FXML
    private void deleteItem() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a product to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Product");
        confirmAlert.setContentText("Are you sure you want to delete '" + selected.getName() + "'?");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteProduct(selected.getId());
            }
        });
    }

    private void deleteProduct(Long productId) {
        statusLabel.setText("Deleting product...");
        
        CompletableFuture.runAsync(() -> {
            try {
                String uri = "/api/products/" + productId + "?userId=" + currentUserId;
                backendClient.delete(uri);
                Platform.runLater(() -> {
                    statusLabel.setText("Product deleted successfully.");
                    loadData();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error deleting product: " + e.getMessage());
                    statusLabel.setText("Error deleting product.");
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
        if (productsTable != null && productsTable.getScene() != null) {
            ThemeManager.applyTheme(productsTable.getScene());
        }
    }

    private void openProductForm(Product product) throws IOException {
        URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/product-form.fxml");
        if (fxmlUrl == null) {
            throw new IOException("Cannot find product-form.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        // Get the controller and set product if editing
        ProductFormController controller = loader.getController();
        if (product != null) {
            controller.setProduct(product);
            controller.setEditMode(true);
        }
        controller.setParentController(this);

        Scene scene = new Scene(root, 500, 600);
        
        // Apply CSS styles
        URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage stage = new Stage();
        stage.setTitle(product == null ? "Add Product" : "Edit Product");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }

    public void onProductSaved() {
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
        // Already on products view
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

