package com.example.demo;

import com.example.demo.model.Quotation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class RejectQuotationDialogController {
    @FXML
    private Label quotationInfoLabel;
    @FXML
    private Button rejectButton;
    @FXML
    private Button cancelButton;
    
    private Quotation quotation;
    private boolean rejected = false;
    
    public void setQuotation(Quotation quotation) {
        this.quotation = quotation;
        if (quotation != null && quotationInfoLabel != null) {
            quotationInfoLabel.setText("Quote Number: " + (quotation.getQuoteNumber() != null ? quotation.getQuoteNumber() : "N/A"));
        }
    }
    
    public boolean isRejected() {
        return rejected;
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
}

