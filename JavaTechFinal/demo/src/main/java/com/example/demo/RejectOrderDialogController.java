package com.example.demo;

import com.example.demo.model.Order;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class RejectOrderDialogController {
    
    @FXML
    private Label orderInfoLabel;
    @FXML
    private Label clientNameLabel;
    @FXML
    private Label totalLabel;
    @FXML
    private Button rejectButton;
    @FXML
    private Button cancelButton;
    
    private Order order;
    private boolean rejected = false;
    
    public void setOrder(Order order) {
        this.order = order;
        if (order != null) {
            orderInfoLabel.setText("Order #" + order.getId());
            clientNameLabel.setText("Client: " + (order.getClientName() != null ? order.getClientName() : "N/A"));
            totalLabel.setText("Total: $" + (order.getSubtotal() != null ? order.getSubtotal().toString() : "0.00"));
        }
    }
    
    @FXML
    private void onReject() {
        rejected = true;
        Stage stage = (Stage) rejectButton.getScene().getWindow();
        stage.close();
    }
    
    @FXML
    private void onCancel() {
        rejected = false;
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
    
    public boolean isRejected() {
        return rejected;
    }
    
    public Order getOrder() {
        return order;
    }
}

