package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

public class OrdersController {

    @FXML
    private TableView<Order> ordersTable;
    @FXML
    private TableColumn<Order, Long> colId;
    @FXML
    private TableColumn<Order, String> colClientName;
    @FXML
    private TableColumn<Order, String> colStatus;
    @FXML
    private TableColumn<Order, String> colCreatedDate;
    @FXML
    private TableColumn<Order, Number> colSubtotal;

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
    private Button acceptButton;
    @FXML
    private Button rejectButton;
    @FXML
    private Button refreshButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Button themeToggleButton;
    @FXML
    private Button threeDViewButton;
    @FXML
    private javafx.scene.control.Label dashboardLabel;
    @FXML
    private javafx.scene.control.Label subtitleLabel;
    @FXML
    private javafx.scene.layout.HBox supplierNavBar;
    @FXML
    private javafx.scene.layout.HBox clientNavBar;

    private final ObservableList<Order> orderList = FXCollections.observableArrayList();
    private FilteredList<Order> filteredList;
    private BackendClient backendClient;
    private Long currentUserId;
    private String currentUserRole;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {
        // Initialize theme manager
        ThemeManager.initialize();
        
        // Initialize theme toggle button
        if (themeToggleButton != null) {
            ThemeManager.updateToggleButton(themeToggleButton);
        }
        
        // Apply theme to current scene
        Platform.runLater(() -> {
            if (ordersTable != null && ordersTable.getScene() != null) {
                ThemeManager.applyTheme(ordersTable.getScene());
            }
        });
        // Get backend client and user ID from session
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        currentUserRole = session.getCurrentUserRole();

        // Set up table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClientName.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            String name = order.getClientName();
            return new javafx.beans.property.SimpleStringProperty(name != null ? name : "N/A");
        });
        colStatus.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            OrderStatus status = order.getStatus();
            return new javafx.beans.property.SimpleStringProperty(status != null ? status.name() : "N/A");
        });
        colCreatedDate.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            String dateStr = order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_TIME_FORMATTER) : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        // Auto-resize columns
        ordersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up filtered list
        filteredList = new FilteredList<>(orderList, p -> true);
        ordersTable.setItems(filteredList);

        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterOrders(newText));

        // Update UI based on user role
        if ("SUPPLIER".equals(currentUserRole)) {
            // Supplier view
            if (dashboardLabel != null) dashboardLabel.setText("SUPPLIER DASHBOARD");
            if (subtitleLabel != null) subtitleLabel.setText("Orders Management");
            if (supplierNavBar != null) {
                supplierNavBar.setVisible(true);
                supplierNavBar.setManaged(true);
            }
            if (clientNavBar != null) {
                clientNavBar.setVisible(false);
                clientNavBar.setManaged(false);
            }
            // Hide Add/Edit/Delete buttons and show Accept/Reject
            if (addButton != null) addButton.setVisible(false);
            if (editButton != null) editButton.setVisible(false);
            if (deleteButton != null) deleteButton.setVisible(false);
            if (acceptButton != null) acceptButton.setVisible(true);
            if (rejectButton != null) rejectButton.setVisible(true);
            // Show Client column for suppliers
            if (colClientName != null) {
                colClientName.setVisible(true);
            }
        } else {
            // Client view
            if (dashboardLabel != null) dashboardLabel.setText("CLIENT DASHBOARD");
            if (subtitleLabel != null) subtitleLabel.setText("My Orders");
            if (supplierNavBar != null) {
                supplierNavBar.setVisible(false);
                supplierNavBar.setManaged(false);
            }
            if (clientNavBar != null) {
                clientNavBar.setVisible(true);
                clientNavBar.setManaged(true);
            }
            // For clients, hide Accept/Reject buttons and Add/Edit/Delete (read-only view)
            if (acceptButton != null) acceptButton.setVisible(false);
            if (rejectButton != null) rejectButton.setVisible(false);
            if (addButton != null) addButton.setVisible(false);
            if (editButton != null) editButton.setVisible(false);
            if (deleteButton != null) deleteButton.setVisible(false);
            // Hide Client column for clients - they only see their own orders
            if (colClientName != null) {
                colClientName.setVisible(false);
            }
        }
        
        // Hide 3D View button for clients - only suppliers can access it
        if (threeDViewButton != null) {
            threeDViewButton.setVisible("SUPPLIER".equals(currentUserRole));
            threeDViewButton.setManaged("SUPPLIER".equals(currentUserRole));
        }

        // Load data asynchronously
        loadData();
        
        // Refresh data when window regains focus (e.g., after creating an order in another window)
        Platform.runLater(() -> {
            if (ordersTable != null && ordersTable.getScene() != null) {
                Stage stage = (Stage) ordersTable.getScene().getWindow();
                stage.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
                    if (isNowFocused && !wasFocused) {
                        // Window regained focus, refresh data
                        loadData();
                    }
                });
            }
        });
    }


    private void filterOrders(String query) {
        if (query == null || query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredList.setPredicate(p -> {
                String clientName = p.getClientName();
                OrderStatus status = p.getStatus();
                return (clientName != null && clientName.toLowerCase().contains(lowerQuery)) ||
                       (status != null && status.name().toLowerCase().contains(lowerQuery)) ||
                       (p.getId() != null && p.getId().toString().contains(query));
            });
        }
        statusLabel.setText("Showing " + filteredList.size() + " orders.");
    }

    @FXML
    private void addItem() {
        try {
            openOrderForm(null);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening add form: " + e.getMessage());
        }
    }

    @FXML
    private void editItem() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an order to edit.");
            return;
        }

        try {
            openOrderForm(selected);
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening edit form: " + e.getMessage());
        }
    }

    @FXML
    private void deleteItem() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an order to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Order");
        confirmAlert.setContentText("Are you sure you want to delete order #" + selected.getId() + "?");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteOrder(selected.getId());
            }
        });
    }

    @FXML
    private void acceptOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an order to accept.");
            return;
        }

        if (selected.getStatus() != OrderStatus.PENDING) {
            showAlert(Alert.AlertType.WARNING, "Only pending orders can be accepted.");
            return;
        }

        try {
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/accept-order-dialog.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find accept-order-dialog.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            AcceptOrderDialogController controller = loader.getController();
            controller.setOrder(selected);

            Scene scene = new Scene(root, 500, 350);

            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Accept Order");
            dialogStage.setScene(scene);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.showAndWait();

            if (controller.isAccepted()) {
                updateOrderStatus(selected.getId(), OrderStatus.CONFIRMED);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening accept dialog: " + e.getMessage());
        }
    }

    @FXML
    private void rejectOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an order to reject.");
            return;
        }

        if (selected.getStatus() != OrderStatus.PENDING) {
            showAlert(Alert.AlertType.WARNING, "Only pending orders can be rejected.");
            return;
        }

        try {
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/reject-order-dialog.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find reject-order-dialog.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            RejectOrderDialogController controller = loader.getController();
            controller.setOrder(selected);

            Scene scene = new Scene(root, 500, 350);

            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Reject Order");
            dialogStage.setScene(scene);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.showAndWait();

            if (controller.isRejected()) {
                updateOrderStatus(selected.getId(), OrderStatus.CANCELLED);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening reject dialog: " + e.getMessage());
        }
    }

    private void updateOrderStatus(Long orderId, OrderStatus newStatus) {
        statusLabel.setText("Updating order status...");
        
        CompletableFuture.runAsync(() -> {
            try {
                // Create status update request matching backend StatusUpdateRequest
                java.util.Map<String, String> requestBody = new java.util.HashMap<>();
                requestBody.put("status", newStatus.name());
                
                String uri = "/api/orders/" + orderId + "/status?userId=" + currentUserId;
                backendClient.patch(uri, requestBody, Order.class);
                
                Platform.runLater(() -> {
                    statusLabel.setText("Order status updated successfully.");
                    showAlert(Alert.AlertType.INFORMATION, "Order status updated to " + newStatus.name() + ".");
                    loadData(); // Reload to show updated status
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error updating order status: " + e.getMessage());
                    statusLabel.setText("Error updating order status.");
                });
            }
        });
    }

    private void deleteOrder(Long orderId) {
        statusLabel.setText("Deleting order...");
        
        CompletableFuture.runAsync(() -> {
            try {
                String uri = "/api/orders/" + orderId + "?userId=" + currentUserId;
                backendClient.delete(uri);
                Platform.runLater(() -> {
                    statusLabel.setText("Order deleted successfully.");
                    loadData();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error deleting order: " + e.getMessage());
                    statusLabel.setText("Error deleting order.");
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
        if (ordersTable != null && ordersTable.getScene() != null) {
            ThemeManager.applyTheme(ordersTable.getScene());
        }
    }

    private void openOrderForm(Order order) throws IOException {
        URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/order-form.fxml");
        if (fxmlUrl == null) {
            throw new IOException("Cannot find order-form.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        // Get the controller and set order if editing
        OrderFormController controller = loader.getController();
        if (order != null) {
            controller.setOrder(order);
            controller.setEditMode(true);
        }
        controller.setParentController(this);

        Scene scene = new Scene(root, 500, 450);
        
        // Apply CSS styles
        URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage stage = new Stage();
        stage.setTitle(order == null ? "Add Order" : "Edit Order");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }

    public void onOrderSaved() {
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
        // Already on orders view
    }
    
    @FXML
    private void navigateToSuppliers() {
        navigateToView("/com/example/demo/fxml/suppliers-view.fxml", "Suppliers", 950, 600);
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
            
            // If navigating to orders view, refresh the data
            if (fxmlPath.contains("orders-view")) {
                // Get the controller and refresh
                Object controller = loader.getController();
                if (controller instanceof OrdersController) {
                    ((OrdersController) controller).loadData();
                }
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error navigating to view: " + e.getMessage());
        }
    }
    
    // Make loadData public so it can be called from outside
    public void loadData() {
        statusLabel.setText("Loading orders...");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                String uri;
                // If supplier, filter by supplier user ID for privacy
                if ("SUPPLIER".equals(currentUserRole) && currentUserId != null) {
                    uri = "/api/orders/supplier/" + currentUserId;
                } else if ("CLIENT".equals(currentUserRole)) {
                    // For clients, get client ID from email and filter orders
                    String userEmail = SessionManager.getInstance().getCurrentUserEmail();
                    if (userEmail != null) {
                        try {
                            com.example.demo.model.Client client = backendClient.get("/api/clients/by-email?email=" + URLEncoder.encode(userEmail, StandardCharsets.UTF_8.toString()), com.example.demo.model.Client.class);
                            if (client != null && client.getId() != null) {
                                uri = "/api/orders/client/" + client.getId();
                            } else {
                                uri = "/api/orders";
                            }
                        } catch (Exception e) {
                            // If can't get client, just load all orders
                            uri = "/api/orders";
                        }
                    } else {
                        uri = "/api/orders";
                    }
                } else {
                    uri = "/api/orders";
                }
                return backendClient.getList(uri, Order.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading orders: " + e.getMessage());
                    statusLabel.setText("Error loading orders.");
                });
                return null;
            }
        }).thenAccept(orders -> {
            if (orders != null) {
                Platform.runLater(() -> {
                    orderList.clear();
                    orderList.addAll(orders);
                    statusLabel.setText("Loaded " + orderList.size() + " orders.");
                });
            }
        });
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

