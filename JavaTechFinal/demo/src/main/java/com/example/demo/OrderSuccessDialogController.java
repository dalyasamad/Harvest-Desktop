package com.example.demo;

import com.example.demo.model.Order;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class OrderSuccessDialogController {
    
    @FXML
    private Label orderIdLabel;
    @FXML
    private Label totalLabel;
    @FXML
    private Button okButton;
    
    public void setOrder(Order order) {
        if (order != null) {
            orderIdLabel.setText("#" + order.getId());
            totalLabel.setText("$" + (order.getSubtotal() != null ? order.getSubtotal().toString() : "0.00"));
        }
    }
    
    @FXML
    private void onOk() {
        Stage stage = (Stage) okButton.getScene().getWindow();
        stage.close();
    }
}

