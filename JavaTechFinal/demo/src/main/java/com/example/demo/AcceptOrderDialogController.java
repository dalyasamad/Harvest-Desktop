package com.example.demo;

import com.example.demo.model.Order;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AcceptOrderDialogController {
    
    @FXML
    private Label orderInfoLabel;
    @FXML
    private Label clientNameLabel;
    @FXML
    private Label totalLabel;
    @FXML
    private Button acceptButton;
    @FXML
    private Button cancelButton;
    
    private Order order;
    private boolean accepted = false;
    
    public void setOrder(Order order) {
        this.order = order;
        if (order != null) {
            orderInfoLabel.setText("Order #" + order.getId());
            clientNameLabel.setText("Client: " + (order.getClientName() != null ? order.getClientName() : "N/A"));
            totalLabel.setText("Total: $" + (order.getSubtotal() != null ? order.getSubtotal().toString() : "0.00"));
        }
    }
    
    @FXML
    private void onAccept() {
        accepted = true;
        Stage stage = (Stage) acceptButton.getScene().getWindow();
        stage.close();
    }
    
    @FXML
    private void onCancel() {
        accepted = false;
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
    
    public boolean isAccepted() {
        return accepted;
    }
    
    public Order getOrder() {
        return order;
    }
}

