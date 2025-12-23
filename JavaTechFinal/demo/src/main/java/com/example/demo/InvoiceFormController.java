package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Client;
import com.example.demo.model.Invoice;
import com.example.demo.model.InvoiceStatus;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class InvoiceFormController {

    @FXML
    private ComboBox<Client> clientComboBox;
    @FXML
    private ChoiceBox<InvoiceStatus> statusChoiceBox;
    @FXML
    private DatePicker issueDatePicker;
    @FXML
    private DatePicker dueDatePicker;
    @FXML
    private TextField subtotalField;
    @FXML
    private TextField amountPaidField;
    @FXML
    private TextField quotationIdField;
    @FXML
    private TextField orderIdField;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private Invoice invoice;
    private boolean isEditMode = false;
    private InvoicesController parentController;
    private BackendClient backendClient;
    private Long currentUserId;
    private ObservableList<Client> clientList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();

        // Set up status choice box
        statusChoiceBox.setItems(FXCollections.observableArrayList(InvoiceStatus.values()));
        statusChoiceBox.setValue(InvoiceStatus.PENDING);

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

        // Set default dates
        issueDatePicker.setValue(LocalDate.now());
        dueDatePicker.setValue(LocalDate.now().plusDays(30));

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

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
        if (invoice != null) {
            // Set client if available
            if (invoice.getClientId() != null) {
                Client matchingClient = clientList.stream()
                    .filter(c -> c.getId().equals(invoice.getClientId()))
                    .findFirst()
                    .orElse(null);
                if (matchingClient != null) {
                    clientComboBox.setValue(matchingClient);
                }
            }

            statusChoiceBox.setValue(invoice.getStatus() != null ? invoice.getStatus() : InvoiceStatus.PENDING);
            issueDatePicker.setValue(invoice.getIssueDate() != null ? invoice.getIssueDate() : LocalDate.now());
            dueDatePicker.setValue(invoice.getDueDate() != null ? invoice.getDueDate() : LocalDate.now().plusDays(30));
            subtotalField.setText(invoice.getSubtotal() != null ? invoice.getSubtotal().toString() : "0.00");
            amountPaidField.setText(invoice.getAmountPaid() != null ? invoice.getAmountPaid().toString() : "0.00");
            
            if (invoice.getQuotationId() != null) {
                quotationIdField.setText(invoice.getQuotationId().toString());
            }
            if (invoice.getOrderId() != null) {
                orderIdField.setText(invoice.getOrderId().toString());
            }
        }
    }

    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
    }

    public void setParentController(InvoicesController parentController) {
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

        if (issueDatePicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an issue date.");
            return;
        }

        if (dueDatePicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a due date.");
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

        BigDecimal amountPaid;
        try {
            String amountPaidText = amountPaidField.getText();
            if (amountPaidText == null || amountPaidText.trim().isEmpty()) {
                amountPaid = BigDecimal.ZERO;
            } else {
                amountPaid = new BigDecimal(amountPaidText.trim());
                if (amountPaid.compareTo(BigDecimal.ZERO) < 0) {
                    showAlert(Alert.AlertType.WARNING, "Amount paid cannot be negative.");
                    return;
                }
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid amount paid format.");
            return;
        }

        // Create or update invoice
        Invoice invoiceToSave;
        if (isEditMode && invoice != null) {
            invoiceToSave = invoice;
        } else {
            invoiceToSave = new Invoice();
        }

        // Set client - create a minimal client object with just the ID
        Client selectedClient = clientComboBox.getValue();
        Client clientRef = new Client();
        clientRef.setId(selectedClient.getId());
        invoiceToSave.setClient(clientRef);
        invoiceToSave.setClientId(selectedClient.getId());

        invoiceToSave.setStatus(statusChoiceBox.getValue());
        invoiceToSave.setIssueDate(issueDatePicker.getValue());
        invoiceToSave.setDueDate(dueDatePicker.getValue());
        invoiceToSave.setSubtotal(subtotal);
        invoiceToSave.setAmountPaid(amountPaid);

        // Optional fields
        if (quotationIdField.getText() != null && !quotationIdField.getText().trim().isEmpty()) {
            try {
                invoiceToSave.setQuotationId(Long.parseLong(quotationIdField.getText().trim()));
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Invalid quotation ID format.");
                return;
            }
        }

        if (orderIdField.getText() != null && !orderIdField.getText().trim().isEmpty()) {
            try {
                invoiceToSave.setOrderId(Long.parseLong(orderIdField.getText().trim()));
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Invalid order ID format.");
                return;
            }
        }

        saveButton.setDisable(true);
        saveButton.setText("Saving...");

        CompletableFuture.runAsync(() -> {
            try {
                Invoice saved;
                if (isEditMode && invoice != null) {
                    String uri = "/api/invoices/" + invoice.getId() + "?userId=" + currentUserId;
                    saved = backendClient.put(uri, invoiceToSave, Invoice.class);
                } else {
                    String uri = "/api/invoices?userId=" + currentUserId;
                    saved = backendClient.post(uri, invoiceToSave, Invoice.class);
                }

                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save");
                    
                    if (parentController != null) {
                        parentController.onInvoiceSaved();
                    }
                    
                    // Close the form
                    Stage stage = (Stage) saveButton.getScene().getWindow();
                    stage.close();
                    
                    showAlert(Alert.AlertType.INFORMATION, "Invoice saved successfully.");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save");
                    showAlert(Alert.AlertType.ERROR, "Error saving invoice: " + e.getMessage());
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

