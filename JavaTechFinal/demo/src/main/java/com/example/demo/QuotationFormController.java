package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.Quotation;
import com.example.demo.model.QuotationItem;
import com.example.demo.model.QuotationStatus;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class QuotationFormController {

    @FXML
    private TextField quoteNumberField;
    @FXML
    private ChoiceBox<QuotationStatus> statusChoiceBox;
    @FXML
    private javafx.scene.control.DatePicker validUntilDatePicker;
    @FXML
    private TextField subtotalField;
    @FXML
    private TableView<QuotationItem> itemsTable;
    @FXML
    private TableColumn<QuotationItem, String> colItemProduct;
    @FXML
    private TableColumn<QuotationItem, Integer> colItemQuantity;
    @FXML
    private TableColumn<QuotationItem, BigDecimal> colItemUnitPrice;
    @FXML
    private TableColumn<QuotationItem, BigDecimal> colItemLineTotal;
    @FXML
    private Button addItemButton;
    @FXML
    private Button editItemButton;
    @FXML
    private Button deleteItemButton;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private Quotation quotation;
    private boolean isEditMode = false;
    private QuotationsController parentController;
    private BackendClient backendClient;
    private Long currentUserId;
    private ObservableList<QuotationItem> itemList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();

        // Set up status choice box
        statusChoiceBox.setItems(FXCollections.observableArrayList(QuotationStatus.values()));
        statusChoiceBox.setValue(QuotationStatus.DRAFT);

        // Set default valid until date (30 days from now)
        validUntilDatePicker.setValue(LocalDate.now().plusDays(30));
        
        // Set default subtotal
        subtotalField.setText("0.00");
        
        // Set up items table
        colItemProduct.setCellValueFactory(cellData -> {
            QuotationItem item = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(item.getProductName());
        });
        colItemQuantity.setCellValueFactory(new PropertyValueFactory<>("qty"));
        colItemUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colItemLineTotal.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        
        itemsTable.setItems(itemList);
        itemsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Add context menu for items table
        ContextMenu contextMenu = new ContextMenu();
        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(e -> onEditItem());
        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(e -> onDeleteItem());
        contextMenu.getItems().addAll(editItem, deleteItem);
        itemsTable.setContextMenu(contextMenu);
    }

    public void setQuotation(Quotation quotation) {
        this.quotation = quotation;
        if (quotation != null) {
            quoteNumberField.setText(quotation.getQuoteNumber() != null ? quotation.getQuoteNumber() : "");

            statusChoiceBox.setValue(quotation.getStatus() != null ? quotation.getStatus() : QuotationStatus.DRAFT);
            
            if (quotation.getValidUntil() != null) {
                validUntilDatePicker.setValue(quotation.getValidUntil());
            } else {
                validUntilDatePicker.setValue(LocalDate.now().plusDays(30));
            }
            
            subtotalField.setText(quotation.getSubtotal() != null ? quotation.getSubtotal().toString() : "0.00");
            
            // Load items if quotation exists
            if (quotation.getId() != null) {
                loadQuotationItems();
            } else if (quotation.getItems() != null) {
                itemList.clear();
                itemList.addAll(quotation.getItems());
                updateSubtotal();
            }
        }
    }

    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
        if (isEditMode) {
            quoteNumberField.setEditable(false);
        }
    }

    public void setParentController(QuotationsController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void save() {
        // Validate inputs
        if (statusChoiceBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a status.");
            return;
        }

        if (validUntilDatePicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a valid until date.");
            return;
        }
        
        // Validate that quotation has items if status is not DRAFT
        if (statusChoiceBox.getValue() != QuotationStatus.DRAFT && itemList.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please add items to the quotation before setting status to " + statusChoiceBox.getValue().name() + ".");
            return;
        }

        // Calculate subtotal from items
        BigDecimal subtotal = calculateSubtotalFromItems();
        
        // Create or update quotation
        Quotation quotationToSave;
        if (isEditMode && quotation != null) {
            quotationToSave = quotation;
        } else {
            quotationToSave = new Quotation();
            // Quote number is auto-generated by backend if not provided
            if (quoteNumberField.getText() != null && !quoteNumberField.getText().trim().isEmpty()) {
                quotationToSave.setQuoteNumber(quoteNumberField.getText().trim());
            }
        }

        // Client is not set - quotations are created without clients, clients pick them later
        // quotationToSave.setClient(null); // Already null by default

        quotationToSave.setStatus(statusChoiceBox.getValue());
        quotationToSave.setValidUntil(validUntilDatePicker.getValue());
        quotationToSave.setSubtotal(subtotal);
        
        // Don't send items list when creating - items are saved separately after quotation is created
        // This prevents issues with null/empty items causing calculation errors in backend
        if (!isEditMode || quotation == null) {
            quotationToSave.setItems(null);
        }

        saveButton.setDisable(true);
        saveButton.setText("Saving...");

        CompletableFuture.runAsync(() -> {
            try {
                Quotation saved;
                if (isEditMode && quotation != null) {
                    String uri = "/api/quotations/" + quotation.getId() + "?userId=" + currentUserId;
                    saved = backendClient.put(uri, quotationToSave, Quotation.class);
                } else {
                    String uri = "/api/quotations?userId=" + currentUserId;
                    saved = backendClient.post(uri, quotationToSave, Quotation.class);
                }
                
                final Quotation savedQuotation = saved;
                final BigDecimal finalSubtotal = subtotal;
                
                // Save all items after quotation is saved
                if (savedQuotation != null && savedQuotation.getId() != null) {
                    saveQuotationItems(savedQuotation.getId());
                    
                    // Recalculate subtotal after items are saved - backend handles this automatically
                }

                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save Quotation");
                    
                    if (parentController != null) {
                        parentController.onQuotationSaved();
                    }
                    
                    // Close the form
                    Stage stage = (Stage) saveButton.getScene().getWindow();
                    stage.close();
                    
                    showAlert(Alert.AlertType.INFORMATION, "Quotation saved successfully.");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    saveButton.setDisable(false);
                    saveButton.setText("Save Quotation");
                    showAlert(Alert.AlertType.ERROR, "Error saving quotation: " + e.getMessage());
                });
            }
        });
    }
    
    private BigDecimal calculateSubtotalFromItems() {
        return itemList.stream()
            .filter(item -> item.getLineTotal() != null)
            .map(QuotationItem::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    private void updateSubtotal() {
        BigDecimal subtotal = calculateSubtotalFromItems();
        Platform.runLater(() -> {
            subtotalField.setText(subtotal.toString());
        });
    }
    
    private void loadQuotationItems() {
        if (quotation == null || quotation.getId() == null) return;
        
        CompletableFuture.supplyAsync(() -> {
            try {
                return backendClient.getList("/api/quotation-items/quotation/" + quotation.getId(), QuotationItem.class);
            } catch (Exception e) {
                return null;
            }
        }).thenAccept(items -> {
            if (items != null) {
                Platform.runLater(() -> {
                    itemList.clear();
                    itemList.addAll(items);
                    updateSubtotal();
                });
            }
        });
    }
    
    private void saveQuotationItems(Long quotationId) {
        // Delete existing items first (for edit mode)
        if (isEditMode && quotation != null && quotation.getId() != null) {
            try {
                List<QuotationItem> existingItems = backendClient.getList(
                    "/api/quotation-items/quotation/" + quotation.getId(), QuotationItem.class);
                for (QuotationItem item : existingItems) {
                    if (item.getId() != null) {
                        backendClient.delete("/api/quotation-items/" + item.getId() + "?userId=" + currentUserId);
                    }
                }
            } catch (Exception e) {
                // Log but continue
                System.err.println("Error deleting existing items: " + e.getMessage());
            }
        }
        
        // Save new items
        for (QuotationItem item : itemList) {
            try {
                // Create quotation reference
                Quotation quotationRef = new Quotation();
                quotationRef.setId(quotationId);
                
                // Create minimal product reference
                com.example.demo.model.Product productRef = new com.example.demo.model.Product();
                productRef.setId(item.getProduct().getId());
                
                // Create item to save
                QuotationItem itemToSave = new QuotationItem();
                itemToSave.setQuotation(quotationRef);
                itemToSave.setProduct(productRef);
                itemToSave.setQty(item.getQty());
                itemToSave.setUnitPrice(item.getUnitPrice());
                itemToSave.setLineTotal(item.getLineTotal());
                
                String uri = "/api/quotation-items?userId=" + currentUserId;
                backendClient.post(uri, itemToSave, QuotationItem.class);
            } catch (Exception e) {
                System.err.println("Error saving quotation item: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void onAddItem() {
        openItemForm(null);
    }
    
    @FXML
    private void onEditItem() {
        QuotationItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an item to edit.");
            return;
        }
        openItemForm(selected);
    }
    
    @FXML
    private void onDeleteItem() {
        QuotationItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an item to delete.");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, 
            "Are you sure you want to delete this item?", 
            ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Delete");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                itemList.remove(selected);
                updateSubtotal();
            }
        });
    }
    
    private void openItemForm(QuotationItem item) {
        try {
            URL fxmlUrl = getClass().getResource("/com/example/demo/fxml/quotation-item-form.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find quotation-item-form.fxml");
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            QuotationItemFormController controller = loader.getController();
            if (item != null) {
                controller.setQuotationItem(item);
                controller.setEditMode(true);
            }
            controller.setParentController(this);
            
            Scene scene = new Scene(root, 450, 250);
            
            URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            Stage stage = new Stage();
            stage.setTitle(item == null ? "Add Item" : "Edit Item");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error opening item form: " + e.getMessage());
        }
    }
    
    public void onItemAddedOrUpdated(QuotationItem item, boolean isEdit) {
        if (isEdit) {
            // Find and update existing item
            for (int i = 0; i < itemList.size(); i++) {
                QuotationItem existing = itemList.get(i);
                if (existing.getId() != null && existing.getId().equals(item.getId())) {
                    itemList.set(i, item);
                    break;
                } else if (existing.getProduct() != null && item.getProduct() != null &&
                          existing.getProduct().getId() != null && item.getProduct().getId() != null &&
                          existing.getProduct().getId().equals(item.getProduct().getId())) {
                    itemList.set(i, item);
                    break;
                }
            }
        } else {
            itemList.add(item);
        }
        updateSubtotal();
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

