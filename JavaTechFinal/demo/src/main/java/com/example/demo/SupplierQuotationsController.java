package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Quotation;
import com.example.demo.model.QuotationStatus;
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
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

public class SupplierQuotationsController {
    
    @FXML
    private Label supplierNameLabel;
    @FXML
    private TableView<Quotation> quotationsTable;
    @FXML
    private TableColumn<Quotation, String> colQuoteNumber;
    @FXML
    private TableColumn<Quotation, String> colQuoteStatus;
    @FXML
    private TableColumn<Quotation, String> colQuoteValidUntil;
    @FXML
    private TableColumn<Quotation, String> colQuoteSubtotal;
    @FXML
    private TextField searchField;
    @FXML
    private Label statusLabel;
    @FXML
    private Button refreshButton;
    @FXML
    private Button backButton;
    @FXML
    private Button viewQuotationButton;
    @FXML
    private Button acceptQuotationButton;
    
    private final ObservableList<Quotation> quotationList = FXCollections.observableArrayList();
    private FilteredList<Quotation> filteredList;
    private BackendClient backendClient;
    private Long supplierId;
    private String supplierName;
    private Long currentClientId; // Store client ID for checking acceptance
    // Map to store acceptance status: quotationId -> isAccepted
    private java.util.Map<Long, Boolean> quotationAcceptanceMap = new java.util.HashMap<>();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        
        // Set up table columns
        colQuoteNumber.setCellValueFactory(new PropertyValueFactory<>("quoteNumber"));
        colQuoteStatus.setCellValueFactory(cellData -> {
            Quotation quotation = cellData.getValue();
            QuotationStatus status = quotation.getStatus();
            return new javafx.beans.property.SimpleStringProperty(status != null ? status.name() : "N/A");
        });
        colQuoteValidUntil.setCellValueFactory(cellData -> {
            Quotation quotation = cellData.getValue();
            String dateStr = quotation.getValidUntil() != null ? quotation.getValidUntil().format(DATE_FORMATTER) : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });
        colQuoteSubtotal.setCellValueFactory(cellData -> {
            Quotation quotation = cellData.getValue();
            java.math.BigDecimal subtotal = quotation.getSubtotal();
            if (subtotal == null || subtotal.compareTo(java.math.BigDecimal.ZERO) == 0) {
                return new javafx.beans.property.SimpleStringProperty("N/A");
            }
            return new javafx.beans.property.SimpleStringProperty("$" + subtotal.toString());
        });
        
        // Auto-resize columns
        quotationsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Set up filtered list
        filteredList = new FilteredList<>(quotationList, p -> true);
        quotationsTable.setItems(filteredList);
        
        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterQuotations(newText));
        
        // Add selection listener to update accept button state
        quotationsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            updateAcceptButtonState();
        });
    }
    
    public void setSupplier(Long supplierId, String supplierName) {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        if (supplierNameLabel != null && supplierName != null) {
            supplierNameLabel.setText("Quotations from: " + supplierName);
        }
        loadData();
    }
    
    private void loadData() {
        if (supplierId == null) {
            statusLabel.setText("No supplier selected.");
            return;
        }
        
        statusLabel.setText("Loading quotations...");
        
        // First, get client ID from user email
        CompletableFuture.supplyAsync(() -> {
            try {
                String userEmail = SessionManager.getInstance().getCurrentUserEmail();
                if (userEmail != null) {
                    com.example.demo.model.Client client = backendClient.get(
                        "/api/clients/by-email?email=" + java.net.URLEncoder.encode(userEmail, java.nio.charset.StandardCharsets.UTF_8.toString()),
                        com.example.demo.model.Client.class
                    );
                    if (client != null && client.getId() != null) {
                        currentClientId = client.getId();
                    }
                }
                return null;
            } catch (Exception e) {
                System.err.println("Error getting client ID: " + e.getMessage());
                return null;
            }
        }).thenCompose(v -> {
            // Load quotations
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return backendClient.getList("/api/quotations/available/by-supplier/" + supplierId, Quotation.class);
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Error loading quotations: " + e.getMessage());
                        statusLabel.setText("Error loading quotations.");
                    });
                    return null;
                }
            });
        }).thenCompose(quotations -> {
            // Load acceptance status for each quotation
            if (quotations == null || quotations.isEmpty() || currentClientId == null) {
                return CompletableFuture.completedFuture(quotations);
            }
            
            return CompletableFuture.supplyAsync(() -> {
                // Fetch acceptance status for each quotation
                quotationAcceptanceMap.clear();
                for (Quotation quotation : quotations) {
                    try {
                        com.example.demo.model.QuoteAcceptance acceptance = backendClient.get(
                            "/api/quote-acceptance/by-quotation/" + quotation.getId() + "/client/" + currentClientId,
                            com.example.demo.model.QuoteAcceptance.class
                        );
                        if (acceptance != null) {
                            quotationAcceptanceMap.put(quotation.getId(), acceptance.isAccepted());
                        } else {
                            quotationAcceptanceMap.put(quotation.getId(), false);
                        }
                    } catch (Exception e) {
                        // If acceptance not found, it means not accepted yet
                        quotationAcceptanceMap.put(quotation.getId(), false);
                    }
                }
                return quotations;
            });
        }).thenAccept(quotations -> {
            if (quotations != null) {
                Platform.runLater(() -> {
                    quotationList.clear();
                    quotationList.addAll(quotations);
                    statusLabel.setText("Loaded " + quotationList.size() + " quotations.");
                    // Update accept button state based on acceptance
                    updateAcceptButtonState();
                });
            }
        });
    }
    
    private void updateAcceptButtonState() {
        if (acceptQuotationButton != null && quotationsTable.getSelectionModel().getSelectedItem() != null) {
            Quotation selected = quotationsTable.getSelectionModel().getSelectedItem();
            Boolean isAccepted = quotationAcceptanceMap.get(selected.getId());
            if (isAccepted != null && isAccepted) {
                acceptQuotationButton.setText("✓ Accepted");
                acceptQuotationButton.setDisable(true);
                acceptQuotationButton.setStyle("-fx-background-color: #9e9e9e; -fx-text-fill: white; -fx-background-radius: 25; -fx-padding: 12 24; -fx-font-size: 14px; -fx-font-weight: 600;");
            } else {
                acceptQuotationButton.setText("✅ Accept");
                acceptQuotationButton.setDisable(false);
                acceptQuotationButton.setStyle("-fx-background-color: linear-gradient(to right, #4CAF50, #45a049); -fx-text-fill: white; -fx-background-radius: 25; -fx-padding: 12 24; -fx-font-size: 14px; -fx-font-weight: 600; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(76,175,80,0.4), 8, 0, 0, 3);");
            }
        }
    }
    
    private void filterQuotations(String query) {
        if (query == null || query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredList.setPredicate(p -> {
                String quoteNumber = p.getQuoteNumber();
                QuotationStatus status = p.getStatus();
                return (quoteNumber != null && quoteNumber.toLowerCase().contains(lowerQuery)) ||
                       (status != null && status.name().toLowerCase().contains(lowerQuery)) ||
                       (p.getId() != null && p.getId().toString().contains(query));
            });
        }
        statusLabel.setText("Showing " + filteredList.size() + " quotations.");
    }
    
    @FXML
    private void refresh() {
        loadData();
    }
    
    @FXML
    private void onBack() {
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.close();
    }
    
    @FXML
    private void onViewQuotation() {
        Quotation selected = quotationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a quotation to view.");
            return;
        }
        updateAcceptButtonState();
        
        // Open checkout view to see quotation details
        try {
            // Get full quotation with items
            CompletableFuture.supplyAsync(() -> {
                try {
                    return backendClient.get("/api/quotations/" + selected.getId(), Quotation.class);
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Error loading quotation details: " + e.getMessage());
                    });
                    return null;
                }
            }).thenAccept(fullQuotation -> {
                if (fullQuotation != null) {
                    Platform.runLater(() -> {
                        openCheckout(fullQuotation);
                    });
                }
            });
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error opening checkout: " + e.getMessage());
        }
    }
    
    @FXML
    private void onAcceptQuotation() {
        Quotation selected = quotationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a quotation to accept.");
            return;
        }
        
        // Open accept dialog
        try {
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/accept-quotation-dialog.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            AcceptQuotationDialogController controller = loader.getController();
            controller.setQuotation(selected);
            
            Scene scene = new Scene(root, 450, 250);
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Accept Quotation");
            dialogStage.setScene(scene);
            dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialogStage.showAndWait();
            
            if (controller.isAccepted()) {
                acceptQuotationAsync(selected.getId(), controller.getSignedBy());
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error opening accept dialog: " + e.getMessage());
        }
    }
    
    private void acceptQuotationAsync(Long quotationId, String signedBy) {
        statusLabel.setText("Accepting quotation...");
        
        CompletableFuture.runAsync(() -> {
            try {
                java.util.Map<String, String> requestBody = new java.util.HashMap<>();
                if (signedBy != null && !signedBy.isEmpty()) {
                    requestBody.put("signedBy", signedBy);
                }
                
                Long currentUserId = SessionManager.getInstance().getCurrentUserId();
                String uri = "/api/quote-acceptance/accept?quotationId=" + quotationId;
                if (currentUserId != null) {
                    uri += "&userId=" + currentUserId;
                }
                
                com.example.demo.model.QuoteAcceptance acceptance = backendClient.post(uri, requestBody, com.example.demo.model.QuoteAcceptance.class);
                
                Platform.runLater(() -> {
                    statusLabel.setText("Quotation accepted successfully.");
                    showAlert(Alert.AlertType.INFORMATION, "Quotation accepted successfully!");
                    // Update acceptance map immediately with actual acceptance status
                    if (acceptance != null) {
                        quotationAcceptanceMap.put(quotationId, acceptance.isAccepted());
                    } else {
                        quotationAcceptanceMap.put(quotationId, true);
                    }
                    // Update button state immediately
                    updateAcceptButtonState();
                    // Refresh table to ensure UI is updated
                    quotationsTable.refresh();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error accepting quotation: " + e.getMessage());
                    statusLabel.setText("Error accepting quotation.");
                });
            }
        });
    }
    
    private void openCheckout(Quotation quotation) {
        try {
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/checkout-view.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            CheckoutController controller = loader.getController();
            controller.setQuotation(quotation);
            // Hide order button when viewing from supplier quotations (read-only view)
            controller.setReadOnlyMode(true);
            
            Scene scene = new Scene(root, 700, 600);
            
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            Stage stage = new Stage();
            stage.setTitle("Quotation Details - #" + quotation.getQuoteNumber());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening quotation details: " + e.getMessage());
        }
    }
    
    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

