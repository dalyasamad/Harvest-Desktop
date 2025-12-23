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
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.concurrent.CompletableFuture;

/**
 * Products View Controller - Read-only view for clients to browse products
 */
public class ProductsViewController {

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
    private Label supplierNameLabel;
    @FXML
    private Button backButton;
    @FXML
    private Button refreshButton;

    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private FilteredList<Product> filteredList;
    private BackendClient backendClient;
    private String supplierName;
    private Long supplierId;

    @FXML
    public void initialize() {
        // Get backend client from session
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();

        // Set up table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStockQuantity.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        colIsActive.setCellValueFactory(cellData -> {
            Product product = cellData.getValue();
            Boolean active = product.getIsActive();
            return new javafx.beans.property.SimpleBooleanProperty(active != null ? active : false);
        });

        // Auto-resize columns
        productsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up filtered list
        filteredList = new FilteredList<>(productList, p -> true);
        productsTable.setItems(filteredList);

        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterProducts(newText));

        // Load data asynchronously (will be triggered after supplier is set)
    }

    public void setSupplier(Long supplierId, String name) {
        this.supplierId = supplierId;
        this.supplierName = name;
        if (supplierNameLabel != null && name != null) {
            supplierNameLabel.setText("Products from: " + name);
        }
        loadData();
    }

    public void setSupplierName(String name) {
        this.supplierName = name;
        if (supplierNameLabel != null && name != null) {
            supplierNameLabel.setText("Products from: " + name);
        }
    }

    private void loadData() {
        if (supplierId == null) {
            statusLabel.setText("No supplier selected.");
            return;
        }
        
        statusLabel.setText("Loading products...");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                // Load active products for the specific supplier
                return backendClient.getList("/api/products/active/supplier/" + supplierId, Product.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading products: " + e.getMessage());
                    statusLabel.setText("Error loading products.");
                });
                return null;
            }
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
                (p.getUnit() != null && p.getUnit().toLowerCase().contains(lowerQuery)) ||
                (p.getId() != null && p.getId().toString().contains(query))
            );
        }
        statusLabel.setText("Showing " + filteredList.size() + " products.");
    }

    @FXML
    private void refresh() {
        loadData();
    }

    @FXML
    private void onBack() {
        // Close this window and return to suppliers view
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

