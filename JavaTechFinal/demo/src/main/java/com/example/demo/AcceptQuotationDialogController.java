package com.example.demo;

import com.example.demo.model.Quotation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AcceptQuotationDialogController {
    @FXML
    private Label quotationInfoLabel;
    @FXML
    private TextField signedByField;
    @FXML
    private Button acceptButton;
    @FXML
    private Button cancelButton;
    
    private Quotation quotation;
    private boolean accepted = false;
    
    public void setQuotation(Quotation quotation) {
        this.quotation = quotation;
        if (quotation != null && quotationInfoLabel != null) {
            quotationInfoLabel.setText("Quote Number: " + (quotation.getQuoteNumber() != null ? quotation.getQuoteNumber() : "N/A"));
        }
    }
    
    public String getSignedBy() {
        String text = signedByField != null ? signedByField.getText() : null;
        return (text != null && !text.trim().isEmpty()) ? text.trim() : null;
    }
    
    public boolean isAccepted() {
        return accepted;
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
}

