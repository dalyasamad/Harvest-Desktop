package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Client;
import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class OrderFormController {

    @FXML
    private ComboBox<Client> clientComboBox;
    @FXML
    private ChoiceBox<OrderStatus> statusChoiceBox;
    @FXML
    private TextField subtotalField;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private Order order;
    private boolean isEditMode = false;
    private OrdersController parentController;
    private BackendClient backendClient;
    private Long currentUserId;
    private ObservableList<Client> clientList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();

        // Set up status choice box
        statusChoiceBox.setItems(FXCollections.observableArrayList(OrderStatus.values()));
        statusChoiceBox.setValue(OrderStatus.PENDING);

        // Set up client combo box
        clientComboBox.setItems(clientList);
        clientComboBox.setCellFactory(param -> new ListCell<Client>() {
            @Override
            protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() != null ? item.getName() : item.getEmail());
                }
            }
        });
        clientComboBox.setButtonCell(new ListCell<Client>() {
            @Override
            protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() != null ? item.getName() : item.getEmail());
                }
            }
        });

        // Set default subtotal
        subtotalField.setText("0.00");

        // Load clients asynchronously
        loadClients();
    }

    private void loadClients() {
        CompletableFuture.supplyAsync(() -> {
            try {
                return backendClient.getList("/api/clients", Client.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading clients: " + e.getMessage());
                });
                return null;
            }
        }).thenAccept(clients -> {
            if (clients != null) {
                Platform.runLater(() -> {
                    clientList.clear();
                    clientList.addAll(clients);
                });
            }
        });
    }

    public void setOrder(Order order) {
        this.order = order;
        if (order != null) {
            // Set client if available
            if (order.getClientId() != null) {
                Client matchingClient = clientList.stream()
                    .filter(c -> c.getId().equals(order.getClientId()))
                    .findFirst()
                    .orElse(null);
                if (matchingClient != null) {
                    clientComboBox.setValue(matchingClient);
                }
            }

            statusChoiceBox.setValue(order.getStatus() != null ? order.getStatus() : OrderStatus.PENDING);
            subtotalField.setText(order.getSubtotal() != null ? order.getSubtotal().toString() : "0.00");
        }
    }

    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
    }

    public void setParentController(OrdersController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void save() {
        // Validate inputs
        if (clientComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a client.");
            return;
        }

        if (statusChoiceBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a status.");
            return;
        }

        BigDecimal subtotal;
        try {
            String subtotalText = subtotalField.getText();
            if (subtotalText == null || subtotalText.trim().isEmpty()) {
                subtotal = BigDecimal.ZERO;
            } else {
                subtotal = new BigDecimal(subtotalText.trim());
                if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
                    showAlert(Alert.AlertType.WARNING, "Subtotal cannot be negative.");
                    return;
                }
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid subtotal format.");
            return;
        }

        // Create or update order
        Order orderToSave;
        if (isEditMode && order != null) {
            orderToSave = order;
        } else {
            orderToSave = new Order();
        }

        // Set client - create a minimal client object with just the ID
        Client selectedClient = clientComboBox.getValue();
        Client clientRef = new Client();
        clientRef.setId(selectedClient.getId());
        orderToSave.setClient(clientRef);
        orderToSave.setClientId(selectedClient.getId());

        orderToSave.setStatus(statusChoiceBox.getValue());
        orderToSave.setSubtotal(subtotal);

        saveButton.setDisable(true);
        saveButton.setText("Saving...");

        CompletableFuture.runAsync(() -> {
            try {
                Order saved;
                if (isEditMode && order != null) {
                    String uri = "/api/orders/" + order.getId() + "?userId=" + currentUserId;
                    saved = backendClient.put(uri, orderToSave, Order.class);
                } else {
                    String uri = "/api/orders?userId=" + currentUserId;
                    saved = backendClient.post(uri, orderToSave, Order.class);
                }

                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save");
                    
                    if (parentController != null) {
                        parentController.onOrderSaved();
                    }
                    
                    // Close the form
                    Stage stage = (Stage) saveButton.getScene().getWindow();
                    stage.close();
                    
                    showAlert(Alert.AlertType.INFORMATION, "Order saved successfully.");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save");
                    showAlert(Alert.AlertType.ERROR, "Error saving order: " + e.getMessage());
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

