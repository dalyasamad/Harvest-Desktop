package com.example.demo;

import com.example.demo.model.Invoice;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public class InvoiceDetailsDialogController {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @FXML
    private Label invoiceNumberLabel;
    @FXML
    private Label clientNameLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label issueDateLabel;
    @FXML
    private Label dueDateLabel;
    @FXML
    private Label subtotalLabel;
    @FXML
    private Label amountPaidLabel;
    @FXML
    private Label balanceDueLabel;
    @FXML
    private Button closeButton;
    
    private Invoice invoice;
    
    @FXML
    public void initialize() {
        // If invoice was set before FXML initialization, populate now
        if (invoice != null) {
            populateInvoiceData();
        }
    }
    
    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
        // If FXML fields are already initialized, populate immediately
        if (invoiceNumberLabel != null) {
            populateInvoiceData();
        }
    }
    
    private void populateInvoiceData() {
        if (invoice == null) return;
        
        // Set invoice number
        if (invoiceNumberLabel != null && invoice.getId() != null) {
            invoiceNumberLabel.setText("Invoice #" + invoice.getId());
        }
        
        // Set client name
        if (clientNameLabel != null) {
            String clientName = invoice.getClientName();
            clientNameLabel.setText(clientName != null ? clientName : "N/A");
        }
        
        // Set status with color styling
        if (statusLabel != null) {
            if (invoice.getStatus() != null) {
                statusLabel.setText(invoice.getStatus().name());
                // Apply color based on status
                String statusColor = "#6b7280"; // default
                String statusName = invoice.getStatus().name();
                if ("PAID".equals(statusName)) {
                    statusColor = "#10b981";
                } else if ("PENDING".equals(statusName)) {
                    statusColor = "#f59e0b";
                } else if ("OVERDUE".equals(statusName)) {
                    statusColor = "#ef4444";
                }
                statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-size: 14px; -fx-font-weight: 600;");
            } else {
                statusLabel.setText("N/A");
            }
        }
        
        // Set dates
        if (issueDateLabel != null) {
            if (invoice.getIssueDate() != null) {
                issueDateLabel.setText(invoice.getIssueDate().format(DATE_FORMATTER));
            } else {
                issueDateLabel.setText("N/A");
            }
        }
        
        if (dueDateLabel != null) {
            if (invoice.getDueDate() != null) {
                dueDateLabel.setText(invoice.getDueDate().format(DATE_FORMATTER));
            } else {
                dueDateLabel.setText("N/A");
            }
        }
        
        // Set financial information
        if (subtotalLabel != null && amountPaidLabel != null && balanceDueLabel != null) {
            BigDecimal subtotal = invoice.getSubtotal() != null ? invoice.getSubtotal() : BigDecimal.ZERO;
            BigDecimal amountPaid = invoice.getAmountPaid() != null ? invoice.getAmountPaid() : BigDecimal.ZERO;
            BigDecimal balanceDue = subtotal.subtract(amountPaid);
            
            subtotalLabel.setText("$" + subtotal.toString());
            amountPaidLabel.setText("$" + amountPaid.toString());
            balanceDueLabel.setText("$" + balanceDue.toString());
        }
    }
    
    @FXML
    private void onClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }
}

