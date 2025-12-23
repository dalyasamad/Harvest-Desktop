package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Product;
import com.example.demo.model.QuotationItem;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class QuotationItemFormController {
    
    @FXML
    private ComboBox<Product> productComboBox;
    @FXML
    private TextField quantityField;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;
    
    private QuotationItem quotationItem;
    private boolean isEditMode = false;
    private QuotationFormController parentController;
    private BackendClient backendClient;
    private Long currentUserId;
    private ObservableList<Product> productList = FXCollections.observableArrayList();
    
    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        
        // Set up product combo box
        productComboBox.setItems(productList);
        productComboBox.setCellFactory(param -> new ListCell<Product>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " - $" + item.getPrice());
                }
            }
        });
        productComboBox.setButtonCell(new ListCell<Product>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " - $" + item.getPrice());
                }
            }
        });
        
        // Load products
        loadProducts();
    }
    
    private void loadProducts() {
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
                });
                return null;
            }
        }).thenCompose(supplierId -> {
            if (supplierId == null) {
                return CompletableFuture.completedFuture(null);
            }
            
            // Load active products for this supplier only
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return backendClient.getList("/api/products/active/supplier/" + supplierId, Product.class);
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Error loading products: " + e.getMessage());
                    });
                    return null;
                }
            });
        }).thenAccept(products -> {
            if (products != null) {
                Platform.runLater(() -> {
                    productList.clear();
                    productList.addAll(products);
                });
            }
        });
    }
    
    public void setQuotationItem(QuotationItem item) {
        this.quotationItem = item;
        if (item != null) {
            if (item.getProduct() != null) {
                Product matchingProduct = productList.stream()
                    .filter(p -> p.getId() != null && p.getId().equals(item.getProduct().getId()))
                    .findFirst()
                    .orElse(null);
                if (matchingProduct != null) {
                    productComboBox.setValue(matchingProduct);
                }
            }
            if (item.getQty() != null) {
                quantityField.setText(item.getQty().toString());
            }
        }
    }
    
    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
    }
    
    public void setParentController(QuotationFormController parentController) {
        this.parentController = parentController;
    }
    
    @FXML
    private void save() {
        if (productComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a product.");
            return;
        }
        
        Integer quantity;
        try {
            if (quantityField.getText() == null || quantityField.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Quantity is required.");
                return;
            }
            quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity <= 0) {
                showAlert(Alert.AlertType.WARNING, "Quantity must be greater than 0.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid quantity format.");
            return;
        }
        
        Product selectedProduct = productComboBox.getValue();
        
        // Validate that requested quantity doesn't exceed available stock
        if (selectedProduct.getStockQuantity() != null && quantity > selectedProduct.getStockQuantity()) {
            showAlert(Alert.AlertType.WARNING, 
                "Insufficient stock! Available: " + selectedProduct.getStockQuantity() + 
                ", Requested: " + quantity + ". Please reduce the quantity.");
            return;
        }
        
        // Create or update quotation item
        if (quotationItem == null) {
            quotationItem = new QuotationItem();
        }
        
        quotationItem.setProduct(selectedProduct);
        quotationItem.setQty(quantity);
        quotationItem.setUnitPrice(selectedProduct.getPrice());
        quotationItem.setLineTotal(selectedProduct.getPrice().multiply(BigDecimal.valueOf(quantity)));
        
        Platform.runLater(() -> {
            if (parentController != null) {
                parentController.onItemAddedOrUpdated(quotationItem, isEditMode);
            }
            
            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();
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

