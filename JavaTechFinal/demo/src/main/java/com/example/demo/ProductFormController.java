package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Product;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public class ProductFormController {

    @FXML
    private TextField nameField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private TextField unitField;
    @FXML
    private TextField priceField;
    @FXML
    private TextField stockQuantityField;
    @FXML
    private CheckBox isActiveCheckBox;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private Product product;
    private boolean isEditMode = false;
    private ProductsController parentController;
    private BackendClient backendClient;
    private Long currentUserId;

    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
    }

    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            nameField.setText(product.getName() != null ? product.getName() : "");
            descriptionField.setText(product.getDescription() != null ? product.getDescription() : "");
            unitField.setText(product.getUnit() != null ? product.getUnit() : "");
            priceField.setText(product.getPrice() != null ? product.getPrice().toString() : "");
            stockQuantityField.setText(product.getStockQuantity() != null ? product.getStockQuantity().toString() : "");
            isActiveCheckBox.setSelected(product.getIsActive() != null ? product.getIsActive() : true);
        }
    }

    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
    }

    public void setParentController(ProductsController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void save() {
        // Validate inputs
        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Name is required.");
            return;
        }

        if (unitField.getText() == null || unitField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Unit is required.");
            return;
        }

        BigDecimal price;
        try {
            if (priceField.getText() == null || priceField.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Price is required.");
                return;
            }
            price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                showAlert(Alert.AlertType.WARNING, "Price cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid price format.");
            return;
        }

        Integer stockQuantity;
        try {
            if (stockQuantityField.getText() == null || stockQuantityField.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Stock quantity is required.");
                return;
            }
            stockQuantity = Integer.parseInt(stockQuantityField.getText().trim());
            if (stockQuantity < 0) {
                showAlert(Alert.AlertType.WARNING, "Stock quantity cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid stock quantity format.");
            return;
        }

        // Create or update product
        Product productToSave;
        if (isEditMode && product != null) {
            productToSave = product;
        } else {
            productToSave = new Product();
        }

        productToSave.setName(nameField.getText().trim());
        productToSave.setDescription(descriptionField.getText() != null ? descriptionField.getText().trim() : null);
        productToSave.setUnit(unitField.getText().trim());
        productToSave.setPrice(price);
        productToSave.setStockQuantity(stockQuantity);
        productToSave.setIsActive(isActiveCheckBox.isSelected());

        saveButton.setDisable(true);
        saveButton.setText("Saving...");

        CompletableFuture.runAsync(() -> {
            try {
                Product saved;
                if (isEditMode && product != null) {
                    String uri = "/api/products/" + product.getId() + "?userId=" + currentUserId;
                    saved = backendClient.put(uri, productToSave, Product.class);
                } else {
                    String uri = "/api/products?userId=" + currentUserId;
                    saved = backendClient.post(uri, productToSave, Product.class);
                }

                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save");
                    
                    if (parentController != null) {
                        parentController.onProductSaved();
                    }
                    
                    // Close the form
                    Stage stage = (Stage) saveButton.getScene().getWindow();
                    stage.close();
                    
                    showAlert(Alert.AlertType.INFORMATION, "Product saved successfully.");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save");
                    showAlert(Alert.AlertType.ERROR, "Error saving product: " + e.getMessage());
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

