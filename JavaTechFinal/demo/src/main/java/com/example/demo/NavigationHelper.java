package com.example.demo;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Helper class for navigation between views
 */
public class NavigationHelper {
    
    public static void navigateToView(Stage currentStage, String fxmlPath, String title) throws IOException {
        URL fxmlUrl = NavigationHelper.class.getResource(fxmlPath);
        if (fxmlUrl == null) {
            throw new IOException("Cannot find FXML file: " + fxmlPath);
        }
        
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        
        Scene scene = new Scene(root);
        
        // Apply CSS styles
        URL cssUrl = NavigationHelper.class.getResource("/com/example/demo/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        
        // Apply theme
        ThemeManager.applyTheme(scene);
        
        currentStage.setScene(scene);
        currentStage.setTitle(title);
        currentStage.sizeToScene();
    }
    
    /**
     * Navigate to a view while preserving window size
     */
    public static void navigateToViewPreservingSize(Stage currentStage, String fxmlPath, String title) throws IOException {
        // Save current window dimensions
        double currentWidth = currentStage.getWidth();
        double currentHeight = currentStage.getHeight();
        boolean wasMaximized = currentStage.isMaximized();
        
        URL fxmlUrl = NavigationHelper.class.getResource(fxmlPath);
        if (fxmlUrl == null) {
            throw new IOException("Cannot find FXML file: " + fxmlPath);
        }
        
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        
        // Use saved dimensions or default
        double newWidth = currentWidth > 0 ? currentWidth : 950;
        double newHeight = currentHeight > 0 ? currentHeight : 600;
        
        Scene scene = new Scene(root, newWidth, newHeight);
        
        // Apply CSS styles
        URL cssUrl = NavigationHelper.class.getResource("/com/example/demo/styles.css");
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
    }
    
    public static void openViewInNewWindow(String fxmlPath, String title, int width, int height) throws IOException {
        URL fxmlUrl = NavigationHelper.class.getResource(fxmlPath);
        if (fxmlUrl == null) {
            throw new IOException("Cannot find FXML file: " + fxmlPath);
        }
        
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        
        Scene scene = new Scene(root, width, height);
        
        // Apply CSS styles
        URL cssUrl = NavigationHelper.class.getResource("/com/example/demo/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        
        // Apply theme
        ThemeManager.applyTheme(scene);
        
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
    }
    
    public static Stage getCurrentStage(javafx.scene.Node node) {
        return (Stage) node.getScene().getWindow();
    }
}

