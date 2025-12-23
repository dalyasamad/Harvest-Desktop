package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Quotation;
import com.example.demo.model.QuotationStatus;
import com.example.demo.model.Supplier;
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
import java.math.BigDecimal;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

public class SuppliersController {

    @FXML
    private TableView<Supplier> suppliersTable;
    @FXML
    private TableColumn<Supplier, Long> colSupId;
    @FXML
    private TableColumn<Supplier, String> colSupName;
    @FXML
    private TableColumn<Supplier, String> colSupEmail;
    @FXML
    private TableColumn<Supplier, String> colSupPhone;
    @FXML
    private TableColumn<Supplier, String> colSupAddress;

    @FXML
    private TableView<Quotation> quotationsTable;
    @FXML
    private TableColumn<Quotation, String> colQuoteNumber;
    @FXML
    private TableColumn<Quotation, String> colQuoteTotal;
    @FXML
    private TableColumn<Quotation, String> colQuoteStatus;

    @FXML
    private Label suppliersStatus;
    @FXML
    private Label clientIndicatorLabel;
    @FXML
    private Label userNameLabel;

    @FXML
    private Button viewSupplierQuotationsButton;
    @FXML
    private Button viewProductsButton;
    @FXML
    private Button createOrderButton;
    @FXML
    private Button viewQuotationDetailsButton;
    @FXML
    private Button refreshButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Button themeToggleButton;
    
    @FXML
    private TextField searchField;

    private final ObservableList<Supplier> supplierList = FXCollections.observableArrayList();
    private FilteredList<Supplier> filteredSuppliers;
    private final ObservableList<Quotation> quotationList = FXCollections.observableArrayList();
    private BackendClient backendClient;
    private Long currentUserId;
    private Long currentClientId; // Store client ID for checking acceptance
    // Map to store acceptance status: quotationId -> isAccepted
    private java.util.Map<Long, Boolean> quotationAcceptanceMap = new java.util.HashMap<>();

    @FXML
    public void initialize() {
        // Get backend client and user info from session
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        
        // Set up client indicator
        String userFullName = session.getCurrentUserFullName();
        if (userFullName != null && !userFullName.isEmpty()) {
            userNameLabel.setText(userFullName);
        }
        clientIndicatorLabel.setText("CLIENT VIEW");

        // Set up supplier table columns
        colSupId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSupName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSupEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colSupPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colSupAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        
        // Auto-resize supplier columns
        suppliersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up filtered list for suppliers
        filteredSuppliers = new FilteredList<>(supplierList, p -> true);
        suppliersTable.setItems(filteredSuppliers);

        // Set up quotation table columns
        colQuoteNumber.setCellValueFactory(new PropertyValueFactory<>("quoteNumber"));
        colQuoteTotal.setCellValueFactory(cellData -> {
            Quotation quotation = cellData.getValue();
            java.math.BigDecimal subtotal = quotation.getSubtotal();
            if (subtotal == null || subtotal.compareTo(java.math.BigDecimal.ZERO) == 0) {
                return new javafx.beans.property.SimpleStringProperty("N/A");
            }
            return new javafx.beans.property.SimpleStringProperty("$" + subtotal.toString());
        });
        colQuoteStatus.setCellValueFactory(cellData -> {
            Quotation quotation = cellData.getValue();
            QuotationStatus status = quotation.getStatus();
            return new javafx.beans.property.SimpleStringProperty(status != null ? status.name() : "N/A");
        });
        
        // Add Accept button column
        TableColumn<Quotation, Void> colAccept = new TableColumn<>("Action");
        colAccept.setPrefWidth(100);
        colAccept.setCellFactory(param -> new TableCell<Quotation, Void>() {
            private final Button acceptButton = new Button("Accept");
            
            {
                acceptButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 4 12; -fx-font-size: 11px; -fx-font-weight: 600; -fx-cursor: hand;");
                acceptButton.setOnAction(event -> {
                    Quotation quotation = getTableView().getItems().get(getIndex());
                    acceptQuotation(quotation);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Quotation quotation = getTableView().getItems().get(getIndex());
                    // Check client-specific acceptance status
                    Boolean isAccepted = quotationAcceptanceMap.get(quotation.getId());
                    if (isAccepted != null && isAccepted) {
                        // Client has accepted this quotation
                        acceptButton.setText("Accepted");
                        acceptButton.setDisable(true);
                        acceptButton.setStyle("-fx-background-color: #9e9e9e; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 4 12; -fx-font-size: 11px; -fx-font-weight: 600;");
                        setGraphic(acceptButton);
                    } else {
                        // Client has not accepted yet
                        acceptButton.setText("Accept");
                        acceptButton.setDisable(false);
                        acceptButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 4 12; -fx-font-size: 11px; -fx-font-weight: 600; -fx-cursor: hand;");
                        setGraphic(acceptButton);
                    }
                }
            }
        });
        quotationsTable.getColumns().add(colAccept);
        
        // Auto-resize quotation columns
        quotationsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        quotationsTable.setItems(quotationList);

        // Add search filter listener
        searchField.textProperty().addListener((obs, oldText, newText) -> filterSuppliers(newText));

        // Load data asynchronously from backend
        loadSuppliers();
        loadQuotations();
    }

    private void loadSuppliers() {
        suppliersStatus.setText("Loading suppliers...");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                return backendClient.getList("/api/suppliers", Supplier.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading suppliers: " + e.getMessage());
                    suppliersStatus.setText("Error loading suppliers.");
                });
                return null;
            }
        }).thenAccept(suppliers -> {
            if (suppliers != null) {
                Platform.runLater(() -> {
                    supplierList.clear();
                    supplierList.addAll(suppliers);
                    suppliersStatus.setText("Loaded " + supplierList.size() + " suppliers.");
                });
            }
        });
    }

    private void loadQuotations() {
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
            // Load ALL available quotations (from all suppliers, regardless of client assignment)
            // The acceptance status will be fetched separately for the current client
            return CompletableFuture.supplyAsync(() -> {
                try {
                    // Always use the general endpoint to get all valid quotations
                    return backendClient.getList("/api/quotations/available", Quotation.class);
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        System.err.println("Error loading available quotations: " + e.getMessage());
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
                        // If acceptance not found (404), it means not accepted yet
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
                    // Refresh the table to update button states
                    quotationsTable.refresh();
                });
            }
        });
    }

    private void filterSuppliers(String query) {
        if (query == null || query.isEmpty()) {
            filteredSuppliers.setPredicate(p -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredSuppliers.setPredicate(p -> {
                String name = p.getName();
                String email = p.getEmail();
                String phone = p.getPhone();
                String address = p.getAddress();
                return (name != null && name.toLowerCase().contains(lowerQuery)) ||
                       (email != null && email.toLowerCase().contains(lowerQuery)) ||
                       (phone != null && phone.toLowerCase().contains(lowerQuery)) ||
                       (address != null && address.toLowerCase().contains(lowerQuery)) ||
                       (p.getId() != null && p.getId().toString().contains(query));
            });
        }
    }

    @FXML
    private void refresh() {
        loadSuppliers();
        loadQuotations();
    }

    @FXML
    private void toggleTheme() {
        ThemeManager.toggleTheme();
        if (themeToggleButton != null) {
            ThemeManager.updateToggleButton(themeToggleButton);
        }
        if (suppliersTable != null && suppliersTable.getScene() != null) {
            ThemeManager.applyTheme(suppliersTable.getScene());
        }
    }

    @FXML
    protected void onViewSupplierQuotations() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a supplier to view their quotations.");
            return;
        }
        
        try {
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/supplier-quotations-view.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find supplier-quotations-view.fxml");
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            SupplierQuotationsController controller = loader.getController();
            controller.setSupplier(selected.getId(), selected.getName());
            
            Scene scene = new Scene(root, 900, 650);
            
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            Stage stage = new Stage();
            stage.setTitle("Quotations from " + selected.getName());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening supplier quotations view: " + e.getMessage());
        }
    }
    
    @FXML
    protected void onViewProducts() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a supplier to view their products.");
            return;
        }
        
        try {
            // Open products view in a new window
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/products-view-client.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find products-view-client.fxml");
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            // Get the controller and set supplier ID and name
            ProductsViewController controller = loader.getController();
            controller.setSupplier(selected.getId(), selected.getName());
            
            Scene scene = new Scene(root, 1000, 700);
            
            // Apply CSS styles
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            Stage stage = new Stage();
            stage.setTitle("Products - " + selected.getName());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening products view: " + e.getMessage());
        }
    }
    
    @FXML
    protected void onViewQuotationDetails() {
        Quotation selected = quotationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a quotation to view details.");
            return;
        }
        
        // Open checkout view to see quotation details (read-only)
        try {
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
            showAlert(Alert.AlertType.ERROR, "Error opening quotation details: " + e.getMessage());
        }
    }
    
    private void acceptQuotation(Quotation quotation) {
        if (quotation == null || quotation.getId() == null) {
            showAlert(Alert.AlertType.WARNING, "Invalid quotation.");
            return;
        }
        
        // Open accept dialog
        try {
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/accept-quotation-dialog.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            AcceptQuotationDialogController controller = loader.getController();
            controller.setQuotation(quotation);
            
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
                acceptQuotationAsync(quotation.getId(), controller.getSignedBy());
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error opening accept dialog: " + e.getMessage());
        }
    }
    
    private void acceptQuotationAsync(Long quotationId, String signedBy) {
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
                    showAlert(Alert.AlertType.INFORMATION, "Quotation accepted successfully!");
                    // Update acceptance map immediately with the actual acceptance status
                    if (acceptance != null) {
                        quotationAcceptanceMap.put(quotationId, acceptance.isAccepted());
                    } else {
                        quotationAcceptanceMap.put(quotationId, true);
                    }
                    // Find the quotation in the list and force update
                    for (int i = 0; i < quotationList.size(); i++) {
                        Quotation q = quotationList.get(i);
                        if (q.getId().equals(quotationId)) {
                            // Force table refresh to update button state immediately
                            quotationsTable.refresh();
                            // Also try to refresh the specific row by getting the cell
                            quotationsTable.getSelectionModel().select(i);
                            quotationsTable.getSelectionModel().clearSelection();
                            break;
                        }
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error accepting quotation: " + e.getMessage());
                });
            }
        });
    }
    
    @FXML
    protected void onCreateOrderFromQuotation() {
        Quotation selected = quotationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a quotation to create an order.");
            return;
        }
        
        try {
            // First, get the full quotation with items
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
    
    private void openCheckout(Quotation quotation) {
        try {
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/checkout-view.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find checkout-view.fxml");
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            // Get the controller and set quotation
            CheckoutController controller = loader.getController();
            controller.setQuotation(quotation);
            
            Scene scene = new Scene(root, 700, 600);
            
            // Apply CSS styles
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            Stage stage = new Stage();
            stage.setTitle("Checkout - Quotation #" + quotation.getQuoteNumber());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening checkout: " + e.getMessage());
        }
    }

    @FXML
    private void navigateToSuppliers() {
        // Already on suppliers view
    }
    
    @FXML
    private void navigateToOrders() {
        navigateToView("/com/example/demo/fxml/orders-view.fxml", "My Orders", 950, 600);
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
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error navigating to view: " + e.getMessage());
        }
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

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
