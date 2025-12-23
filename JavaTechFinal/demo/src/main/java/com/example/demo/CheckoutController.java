package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Order;
import com.example.demo.model.Quotation;
import com.example.demo.model.QuotationItem;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public class CheckoutController {
    
    @FXML
    private Label quotationNumberLabel;
    @FXML
    private Label totalLabel;
    @FXML
    private TableView<QuotationItem> itemsTable;
    @FXML
    private TableColumn<QuotationItem, String> colProductName;
    @FXML
    private TableColumn<QuotationItem, Integer> colQuantity;
    @FXML
    private TableColumn<QuotationItem, BigDecimal> colUnitPrice;
    @FXML
    private TableColumn<QuotationItem, BigDecimal> colLineTotal;
    @FXML
    private Button confirmOrderButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Label statusLabel;
    
    private Quotation quotation;
    private BackendClient backendClient;
    private Long currentUserId;
    private boolean readOnlyMode = false;
    
    public void setQuotation(Quotation quotation) {
        this.quotation = quotation;
        if (quotation != null) {
            loadQuotationDetails();
        }
    }
    
    public void setReadOnlyMode(boolean readOnly) {
        this.readOnlyMode = readOnly;
        if (confirmOrderButton != null) {
            confirmOrderButton.setVisible(!readOnly);
            confirmOrderButton.setManaged(!readOnly);
        }
    }
    
    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        
        // Set up table columns
        colProductName.setCellValueFactory(cellData -> {
            QuotationItem item = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(item.getProductName());
        });
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("qty"));
        colUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colLineTotal.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        
        itemsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }
    
    private void loadQuotationDetails() {
        if (quotation == null) return;
        
        Platform.runLater(() -> {
            if (quotation.getQuoteNumber() != null) {
                quotationNumberLabel.setText("Quotation #" + quotation.getQuoteNumber());
            } else {
                quotationNumberLabel.setText("Quotation #" + quotation.getId());
            }
            
            if (quotation.getSubtotal() != null) {
                totalLabel.setText("Total: $" + quotation.getSubtotal().toString());
            }
            
            // Load items if available
            if (quotation.getItems() != null && !quotation.getItems().isEmpty()) {
                ObservableList<QuotationItem> items = FXCollections.observableArrayList(quotation.getItems());
                itemsTable.setItems(items);
            } else {
                // Fetch items from backend if not included
                loadQuotationItems();
            }
            
            // Check if quotation already has an order (prevent reordering)
            if (!readOnlyMode && quotation.getId() != null) {
                checkExistingOrder();
            }
        });
    }
    
    private void checkExistingOrder() {
        CompletableFuture.supplyAsync(() -> {
            try {
                // Check for orders by this specific client (not all clients)
                return backendClient.getList("/api/orders/quotation/" + quotation.getId() + "/client?userId=" + currentUserId, Order.class);
            } catch (Exception e) {
                return null;
            }
        }).thenAccept(existingOrders -> {
            Platform.runLater(() -> {
                if (existingOrders != null && !existingOrders.isEmpty()) {
                    // This client already has an order - disable order button
                    if (confirmOrderButton != null) {
                        confirmOrderButton.setDisable(true);
                        confirmOrderButton.setText("Already Ordered");
                    }
                    if (statusLabel != null) {
                        statusLabel.setText("You have already ordered this quotation. Order #" + existingOrders.get(0).getId());
                    }
                }
            });
        });
    }
    
    private void loadQuotationItems() {
        if (quotation == null || quotation.getId() == null) return;
        
        CompletableFuture.supplyAsync(() -> {
            try {
                return backendClient.getList("/api/quotation-items/quotation/" + quotation.getId(), 
                    com.example.demo.model.QuotationItem.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Error loading items: " + e.getMessage());
                });
                return null;
            }
        }).thenAccept(items -> {
            if (items != null) {
                Platform.runLater(() -> {
                    ObservableList<QuotationItem> itemList = FXCollections.observableArrayList(items);
                    itemsTable.setItems(itemList);
                });
            }
        });
    }
    
    @FXML
    private void onConfirmOrder() {
        if (quotation == null || quotation.getId() == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid quotation. Cannot create order.");
            return;
        }
        
        // Check if this client already has an order for this quotation - prevent reordering
        CompletableFuture.supplyAsync(() -> {
            try {
                // Check for orders by this specific client (not all clients)
                return backendClient.getList("/api/orders/quotation/" + quotation.getId() + "/client?userId=" + currentUserId, Order.class);
            } catch (Exception e) {
                return null;
            }
        }).thenAccept(existingOrders -> {
            Platform.runLater(() -> {
                if (existingOrders != null && !existingOrders.isEmpty()) {
                    // This client already has an order - prevent reordering
                    StringBuilder message = new StringBuilder();
                    message.append("You have already ordered this quotation!\n\n");
                    message.append("Your existing order(s):\n");
                    for (Order existingOrder : existingOrders) {
                        message.append("  • Order #").append(existingOrder.getId());
                        if (existingOrder.getStatus() != null) {
                            message.append(" - Status: ").append(existingOrder.getStatus());
                        }
                        message.append("\n");
                    }
                    message.append("\nYou cannot order the same quotation again.");
                    
                    showAlert(Alert.AlertType.WARNING, message.toString());
                    confirmOrderButton.setDisable(true);
                } else {
                    // No existing order for this client - proceed normally
                    createNewOrder();
                }
            });
        });
    }
    
    private void createNewOrder() {
        confirmOrderButton.setDisable(true);
        statusLabel.setText("Creating order...");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                String uri = "/api/orders/from-quotation/" + quotation.getId();
                String queryParam = "userId=" + currentUserId;
                return backendClient.postWithQueryParam(uri, queryParam, Order.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Error: " + e.getMessage());
                    confirmOrderButton.setDisable(false);
                    showAlert(Alert.AlertType.ERROR, "Failed to create order: " + e.getMessage());
                });
                return null;
            }
        }).thenAccept(order -> {
            if (order != null) {
                Platform.runLater(() -> {
                    // Show modern success dialog
                    try {
                        URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/order-success-dialog.fxml");
                        if (fxmlUrl == null) {
                            throw new IOException("Cannot find order-success-dialog.fxml");
                        }

                        FXMLLoader loader = new FXMLLoader(fxmlUrl);
                        Parent root = loader.load();

                        OrderSuccessDialogController controller = loader.getController();
                        controller.setOrder(order);

                        Scene scene = new Scene(root, 500, 400);

                        URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
                        if (cssUrl != null) {
                            scene.getStylesheets().add(cssUrl.toExternalForm());
                        }

                        Stage dialogStage = new Stage();
                        dialogStage.setTitle("Order Confirmed");
                        dialogStage.setScene(scene);
                        dialogStage.initModality(Modality.APPLICATION_MODAL);
                        dialogStage.showAndWait();
                    } catch (IOException e) {
                        // Fallback to basic alert if dialog fails
                        showAlert(Alert.AlertType.INFORMATION, 
                            "Order created successfully!\nOrder ID: " + order.getId() + 
                            "\nTotal: $" + (order.getSubtotal() != null ? order.getSubtotal().toString() : "0.00"));
                    }
                    
                    // Close the checkout window
                    Stage stage = (Stage) confirmOrderButton.getScene().getWindow();
                    stage.close();
                });
            }
        });
    }
    
    @FXML
    private void onCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
    
    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

