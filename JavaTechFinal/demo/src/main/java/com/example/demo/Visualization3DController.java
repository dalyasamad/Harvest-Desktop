package com.example.demo;

import com.example.demo.api.BackendClient;
import com.example.demo.api.SessionManager;
import com.example.demo.model.ProductRevenueDTO;
import javafx.animation.Animation;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point3D;
import javafx.scene.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Cylinder;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Visualization3DController {

    @FXML
    private VBox sceneContainer;
    @FXML
    private Label statusLabel;
    @FXML
    private Button refreshButton;
    @FXML
    private Button themeToggleButton;
    @FXML
    private Button backButton;

    private BackendClient backendClient;
    private Long currentUserId;
    private String currentUserRole;
    private Group root3D;
    private PerspectiveCamera camera;
    private RotateTransition rotateTransition;
    private SubScene subScene;
    private double mousePosX, mousePosY;
    private double mouseOldX, mouseOldY;
    private double cameraDistance = 2000;
    private Rotate rotateX = new Rotate(0, Rotate.X_AXIS);
    private Rotate rotateY = new Rotate(0, Rotate.Y_AXIS);

    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        backendClient = session.getBackendClient();
        currentUserId = session.getCurrentUserId();
        currentUserRole = session.getCurrentUserRole();

        // Check if user is a supplier - only suppliers can access 3D visualization
        if (!"SUPPLIER".equals(currentUserRole)) {
            showAlert(Alert.AlertType.WARNING, "3D Visualization is only available for suppliers.");
            goBack();
            return;
        }

        // Initialize theme toggle button
        if (themeToggleButton != null) {
            ThemeManager.updateToggleButton(themeToggleButton);
        }

        // Apply theme to current scene
        if (sceneContainer != null && sceneContainer.getScene() != null) {
            ThemeManager.applyTheme(sceneContainer.getScene());
        }

        // Load and display 3D visualization
        loadData();
    }

    private void loadData() {
        statusLabel.setText("Loading revenue data...");

        CompletableFuture.supplyAsync(() -> {
            try {
                // Only load data if user is a supplier
                if (!"SUPPLIER".equals(currentUserRole) || currentUserId == null) {
                    return null;
                }
                String uri = "/api/invoice-items/revenue-stats?supplierUserId=" + currentUserId;
                return backendClient.getList(uri, ProductRevenueDTO.class);
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error loading revenue data: " + e.getMessage());
                    statusLabel.setText("Error loading data.");
                });
                return null;
            }
        }).thenAccept(data -> {
            Platform.runLater(() -> {
                if (data != null && !data.isEmpty()) {
                    create3DVisualization(data);
                    statusLabel.setText("Showing " + data.size() + " products by revenue");
                } else {
                    // No data available - show friendly message
                    statusLabel.setText("No revenue data available yet. Revenue data appears after orders are confirmed and invoices are generated.");
                    if (sceneContainer != null) {
                        sceneContainer.getChildren().clear();
                    }
                }
            });
        });
    }

    private void create3DVisualization(List<ProductRevenueDTO> data) {
        if (data == null || data.isEmpty()) {
            statusLabel.setText("No revenue data available.");
            return;
        }

        // Show all products (or limit to top 20 for performance)
        List<ProductRevenueDTO> products = data.stream()
                .limit(20)
                .toList();

        // Find max revenue for scaling
        BigDecimal maxRevenue = products.stream()
                .map(ProductRevenueDTO::getTotalRevenue)
                .filter(r -> r != null)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.valueOf(100));

        // Create 3D scene
        root3D = new Group();
        camera = new PerspectiveCamera(true);
        camera.setFieldOfView(60);
        camera.setNearClip(0.1);
        camera.setFarClip(10000);
        camera.setTranslateZ(-2000);

        // Add lighting
        AmbientLight ambientLight = new AmbientLight(Color.WHITE);
        ambientLight.setColor(Color.rgb(200, 200, 200));
        root3D.getChildren().add(ambientLight);

        PointLight pointLight = new PointLight(Color.WHITE);
        pointLight.setTranslateX(500);
        pointLight.setTranslateY(-500);
        pointLight.setTranslateZ(-500);
        root3D.getChildren().add(pointLight);

        // Create bars for each product
        double barSpacing = 120;
        double startX = -(products.size() - 1) * barSpacing / 2;
        double maxHeight = 400;
        double baseY = 200; // Base position for bars
        double barRadius = 40;

        for (int i = 0; i < products.size(); i++) {
            ProductRevenueDTO product = products.get(i);
            BigDecimal revenue = product.getTotalRevenue() != null ? product.getTotalRevenue() : BigDecimal.ZERO;
            
            // Calculate bar height (scaled to max height)
            double height = revenue.divide(maxRevenue, 2, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(maxHeight))
                    .doubleValue();
            height = Math.max(height, 30); // Minimum height for visibility

            double barX = startX + i * barSpacing;

            // Create 3D bar with rounded edges using Cylinder (vertical orientation)
            Cylinder bar = new Cylinder(barRadius, height);
            bar.setTranslateX(barX);
            bar.setTranslateY(baseY - height / 2); // Position from base (center of cylinder)
            // Cylinder is already vertical by default, no rotation needed

            // Enhanced material with gradient and depth effect
            PhongMaterial material = new PhongMaterial();
            double colorRatio = revenue.divide(maxRevenue, 2, java.math.RoundingMode.HALF_UP).doubleValue();
            
            // Create gradient effect - darker at bottom, lighter at top
            Color baseColor = Color.hsb(120 + (1 - colorRatio) * 60, 0.8, 0.8); // Green to yellow gradient
            
            material.setDiffuseColor(baseColor);
            material.setSpecularColor(Color.WHITE);
            material.setSpecularPower(64.0); // Enhanced specular for depth effect
            bar.setMaterial(material);

            // Add hover effect
            bar.setOnMouseEntered(e -> {
                bar.setScaleX(1.2);
                bar.setScaleY(1.2);
                bar.setScaleZ(1.2);
                statusLabel.setText(product.getProductName() + ": $" + revenue + " (Qty: " + 
                    (product.getTotalQuantity() != null ? product.getTotalQuantity() : 0) + ")");
            });
            bar.setOnMouseExited(e -> {
                bar.setScaleX(1.0);
                bar.setScaleY(1.0);
                bar.setScaleZ(1.0);
                statusLabel.setText("Showing " + products.size() + " products by revenue");
            });

            // Add click interaction
            bar.setOnMouseClicked(e -> {
                showProductDetails(product);
            });

            root3D.getChildren().add(bar);

            // Add product name label below bar (larger, more visible text)
            String labelText = product.getProductName();
            if (labelText.length() > 12) {
                labelText = labelText.substring(0, 10) + "..";
            }
            
            Text label = new Text(labelText);
            label.setFill(Color.WHITE);
            label.setFont(Font.font("Arial", FontWeight.BOLD, 16)); // Increased from 10 to 16
            label.setStroke(Color.rgb(0, 0, 0, 0.3)); // Subtle stroke for better visibility
            label.setStrokeWidth(0.5);
            
            // Center the label under the bar
            double textWidth = label.getBoundsInLocal().getWidth();
            label.setTranslateX(barX - textWidth / 2);
            label.setTranslateY(baseY + 30); // Position below the bar base
            label.setTranslateZ(0); // Keep on same Z plane as bars
            label.setRotationAxis(Rotate.X_AXIS);
            label.setRotate(0); // No rotation - flat readable text
            
            root3D.getChildren().add(label);
        }

        // Create SubScene with autoresize binding
        subScene = new SubScene(root3D, 1000, 600, true, SceneAntialiasing.BALANCED);
        subScene.setCamera(camera);
        subScene.setFill(Color.rgb(26, 26, 26));
        
        // Bind SubScene size to container for autoresize
        if (sceneContainer != null) {
            subScene.widthProperty().bind(sceneContainer.widthProperty().subtract(50));
            subScene.heightProperty().bind(sceneContainer.heightProperty().subtract(50));
        }

        // Add mouse controls for rotation and zoom
        subScene.setOnMousePressed((MouseEvent me) -> {
            mousePosX = me.getSceneX();
            mousePosY = me.getSceneY();
            mouseOldX = rotateY.getAngle();
            mouseOldY = rotateX.getAngle();
        });

        subScene.setOnMouseDragged((MouseEvent me) -> {
            rotateY.setAngle(mouseOldX + (me.getSceneX() - mousePosX) * 0.5);
            rotateX.setAngle(mouseOldY - (me.getSceneY() - mousePosY) * 0.5);
        });
        
        // Add mouse wheel zoom
        subScene.setOnScroll((javafx.scene.input.ScrollEvent event) -> {
            double zoomFactor = 1.05;
            if (event.getDeltaY() < 0) {
                zoomFactor = 1.0 / zoomFactor;
            }
            cameraDistance *= zoomFactor;
            cameraDistance = Math.max(500, Math.min(5000, cameraDistance)); // Limit zoom range
            camera.setTranslateZ(-cameraDistance);
        });

        // Apply rotation transforms
        root3D.getTransforms().addAll(rotateX, rotateY);

        // Auto-rotation disabled - user can manually rotate with mouse drag

        // Add to container
        sceneContainer.getChildren().clear();
        sceneContainer.getChildren().add(subScene);
    }

    private void showProductDetails(ProductRevenueDTO product) {
        // Create a custom styled dialog
        Stage dialogStage = new Stage();
        dialogStage.setTitle("Product Revenue Details");
        dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        
        VBox dialogVBox = new VBox(20);
        dialogVBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #f5f7fa); " +
                           "-fx-padding: 30; -fx-background-radius: 12;");
        dialogVBox.setPrefWidth(400);
        
        // Header with product name
        Label headerLabel = new Label(product.getProductName());
        headerLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Details section
        VBox detailsBox = new VBox(12);
        detailsBox.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-padding: 20; " +
                           "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 2);");
        
        // Product ID
        HBox idBox = new HBox(10);
        Label idLabel = new Label("Product ID:");
        idLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #6b7280; -fx-font-size: 14px;");
        Label idValue = new Label(String.valueOf(product.getProductId()));
        idValue.setStyle("-fx-text-fill: #2c3e50; -fx-font-size: 14px;");
        idBox.getChildren().addAll(idLabel, idValue);
        
        // Revenue
        HBox revenueBox = new HBox(10);
        Label revenueLabel = new Label("Total Revenue:");
        revenueLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #6b7280; -fx-font-size: 14px;");
        Label revenueValue = new Label("$" + product.getTotalRevenue());
        revenueValue.setStyle("-fx-text-fill: #1f8a46; -fx-font-size: 16px; -fx-font-weight: bold;");
        revenueBox.getChildren().addAll(revenueLabel, revenueValue);
        
        // Quantity
        HBox qtyBox = new HBox(10);
        Label qtyLabel = new Label("Total Quantity Sold:");
        qtyLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #6b7280; -fx-font-size: 14px;");
        Label qtyValue = new Label(String.valueOf(product.getTotalQuantity() != null ? product.getTotalQuantity() : 0));
        qtyValue.setStyle("-fx-text-fill: #2c3e50; -fx-font-size: 14px;");
        qtyBox.getChildren().addAll(qtyLabel, qtyValue);
        
        detailsBox.getChildren().addAll(idBox, revenueBox, qtyBox);
        
        // Close button
        Button closeButton = new Button("Close");
        closeButton.setStyle("-fx-background-color: linear-gradient(to right, #ff8a1f, #ff9f40); " +
                           "-fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 30; " +
                           "-fx-font-size: 14px; -fx-font-weight: 600; -fx-cursor: hand;");
        closeButton.setOnAction(e -> dialogStage.close());
        
        dialogVBox.getChildren().addAll(headerLabel, detailsBox, closeButton);
        dialogVBox.setAlignment(javafx.geometry.Pos.CENTER);
        
        Scene dialogScene = new Scene(dialogVBox);
        dialogStage.setScene(dialogScene);
        dialogStage.setResizable(false);
        dialogStage.showAndWait();
    }

    @FXML
    private void refresh() {
        if (rotateTransition != null) {
            rotateTransition.stop();
        }
        loadData();
    }

    @FXML
    private void toggleTheme() {
        ThemeManager.toggleTheme();
        if (themeToggleButton != null) {
            ThemeManager.updateToggleButton(themeToggleButton);
        }
        if (sceneContainer != null && sceneContainer.getScene() != null) {
            ThemeManager.applyTheme(sceneContainer.getScene());
        }
    }

    @FXML
    private void goBack() {
        try {
            Stage currentStage = (Stage) backButton.getScene().getWindow();
            
            // Navigate back to products view (or main dashboard)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo/fxml/products-view.fxml"));
            Parent root = loader.load();
            
            javafx.scene.Scene scene = new Scene(root, currentStage.getWidth(), currentStage.getHeight());
            
            java.net.URL cssUrl = getClass().getResource("/com/example/demo/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            
            ThemeManager.applyTheme(scene);
            currentStage.setScene(scene);
            currentStage.setTitle("HARVEST - Products Dashboard");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error navigating back: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

