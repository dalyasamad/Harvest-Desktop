package com.example.demo;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/**
 * Manages theme switching between light and dark modes
 */
public class ThemeManager {
    
    private static final String THEME_PREF_KEY = "theme";
    private static final String LIGHT_THEME = "light";
    private static final String DARK_THEME = "dark";
    private static String currentTheme = LIGHT_THEME;
    
    private static final Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
    
    // Store original styles before modification
    private static final Map<Node, String> originalStyles = new HashMap<>();
    
    /**
     * Initialize theme from preferences
     */
    public static void initialize() {
        currentTheme = prefs.get(THEME_PREF_KEY, LIGHT_THEME);
    }
    
    /**
     * Get current theme
     */
    public static String getCurrentTheme() {
        return currentTheme;
    }
    
    /**
     * Check if dark theme is active
     */
    public static boolean isDarkTheme() {
        return DARK_THEME.equals(currentTheme);
    }
    
    /**
     * Toggle between light and dark theme
     */
    public static void toggleTheme() {
        currentTheme = isDarkTheme() ? LIGHT_THEME : DARK_THEME;
        prefs.put(THEME_PREF_KEY, currentTheme);
    }
    
    /**
     * Apply theme to a scene
     */
    public static void applyTheme(Scene scene) {
        if (scene == null) return;
        
        // Check if this is a login view - don't apply any theme to login
        boolean isLoginView = isLoginView(scene);
        
        // For login views, completely skip theme application - keep original orange
        if (isLoginView) {
            // Remove any theme CSS that might have been added
            scene.getStylesheets().removeIf(url -> url.contains("light-theme.css") || url.contains("dark-theme.css"));
            return; // Exit early, don't apply any theme modifications
        }
        
        // Remove existing theme stylesheets
        scene.getStylesheets().removeIf(url -> url.contains("light-theme.css") || url.contains("dark-theme.css"));
        
        // Always store original styles FIRST (before any modifications or clearing)
        // This ensures we have the true original FXML styles
        if (scene.getRoot() != null) {
            storeOriginalStyles(scene.getRoot());
        }
        
        // Add appropriate theme stylesheet for non-login views
        String themeFile = isDarkTheme() ? "dark-theme.css" : "light-theme.css";
        URL themeUrl = ThemeManager.class.getResource("/com/example/demo/" + themeFile);
        if (themeUrl != null) {
            scene.getStylesheets().add(themeUrl.toExternalForm());
        }
        
        // Apply or restore styles based on theme
        if (scene.getRoot() != null) {
            if (isDarkTheme()) {
                // Apply dark theme modifications
                applyDarkThemeStyles(scene.getRoot());
            } else {
                // Restore original styles for light theme
                restoreOriginalStyles(scene.getRoot());
            }
        }
    }
    
    /**
     * Check if scene is a login view
     */
    private static boolean isLoginView(Scene scene) {
        if (scene == null || scene.getRoot() == null) return false;
        
        Node root = scene.getRoot();
        
        // Check root style class - this is the primary detection method
        if (root.getStyleClass().contains("login-root")) {
            return true;
        }
        
        // Check if scene title contains "Login" (backup detection)
        if (scene.getWindow() instanceof javafx.stage.Stage) {
            javafx.stage.Stage stage = (javafx.stage.Stage) scene.getWindow();
            String title = stage.getTitle();
            if (title != null && (title.toLowerCase().contains("login") || title.toLowerCase().contains("harvest - login"))) {
                return true;
            }
        }
        
        // Check controller class name as additional backup
        Object userData = root.getUserData();
        if (userData != null && userData.toString().contains("LoginController")) {
            return true;
        }
        
        // Check if any child has login-root class
        return checkForLoginRoot(root);
    }
    
    /**
     * Recursively check for login-root style class
     */
    private static boolean checkForLoginRoot(Node node) {
        if (node == null) return false;
        if (node.getStyleClass().contains("login-root")) return true;
        
        if (node instanceof javafx.scene.Parent) {
            javafx.scene.Parent parent = (javafx.scene.Parent) node;
            for (Node child : parent.getChildrenUnmodifiable()) {
                if (checkForLoginRoot(child)) return true;
            }
        }
        return false;
    }
    
    /**
     * Clear stored styles for a node tree
     */
    private static void clearStoredStyles(Node node) {
        if (node == null) return;
        originalStyles.remove(node);
        
        if (node instanceof javafx.scene.Parent) {
            javafx.scene.Parent parent = (javafx.scene.Parent) node;
            for (Node child : parent.getChildrenUnmodifiable()) {
                clearStoredStyles(child);
            }
        }
    }
    
    /**
     * Store original styles before modification
     */
    private static void storeOriginalStyles(Node node) {
        if (node == null) return;
        
        // Store original style if not already stored (preserve first seen style from FXML)
        // This is the true original before any theme modifications
        if (!originalStyles.containsKey(node)) {
            String currentStyle = node.getStyle();
            // Only store if it's not already a dark theme modification
            if (currentStyle == null || currentStyle.isEmpty() || 
                (!currentStyle.contains("#1e1e1e") && !currentStyle.contains("#121212") && 
                 !currentStyle.contains("#2a2a2a") && !currentStyle.contains("#1a1a1a"))) {
                originalStyles.put(node, currentStyle != null ? currentStyle : "");
            }
        }
        
        // Recursively process children
        if (node instanceof javafx.scene.Parent) {
            javafx.scene.Parent parent = (javafx.scene.Parent) node;
            for (Node child : parent.getChildrenUnmodifiable()) {
                storeOriginalStyles(child);
            }
        }
    }
    
    /**
     * Restore original styles
     */
    private static void restoreOriginalStyles(Node node) {
        if (node == null) return;
        
        // Restore original style if it was stored
        if (originalStyles.containsKey(node)) {
            String originalStyle = originalStyles.get(node);
            node.setStyle(originalStyle != null ? originalStyle : "");
            // Don't remove from map yet - keep it for future toggles
        } else {
            // If no stored style, clear any modifications (set to empty or original FXML style)
            // This handles nodes that were modified but not stored
            String currentStyle = node.getStyle();
            if (currentStyle != null && !currentStyle.isEmpty()) {
                // Check if style contains dark theme modifications
                if (currentStyle.contains("#1e1e1e") || currentStyle.contains("#121212") || 
                    currentStyle.contains("#2a2a2a") || currentStyle.contains("#1a1a1a")) {
                    // This was modified by dark theme, restore to empty to let FXML/CSS take over
                    node.setStyle("");
                }
            }
        }
        
        // Recursively process children
        if (node instanceof javafx.scene.Parent) {
            javafx.scene.Parent parent = (javafx.scene.Parent) node;
            for (Node child : parent.getChildrenUnmodifiable()) {
                restoreOriginalStyles(child);
            }
        }
    }
    
    /**
     * Recursively apply dark theme styles to override inline styles
     */
    private static void applyDarkThemeStyles(Node node) {
        if (node == null) return;
        
        // Skip login root and any login-related nodes - keep them orange
        if (node.getStyleClass().contains("login-root") || 
            node.getStyleClass().contains("login-card")) {
            return;
        }
        
        String style = node.getStyle();
        if (style != null && !style.isEmpty()) {
            String newStyle = style;
            boolean modified = false;
            
            // Override white/light backgrounds with dark colors
            if (style.contains("-fx-background-color: white") || 
                style.contains("-fx-background-color: #ffffff")) {
                newStyle = newStyle.replaceAll("-fx-background-color:\\s*white", "-fx-background-color: #1e1e1e");
                newStyle = newStyle.replaceAll("-fx-background-color:\\s*#ffffff", "-fx-background-color: #1e1e1e");
                modified = true;
            } else if (style.contains("-fx-background-color: #f5f7fa")) {
                newStyle = newStyle.replaceAll("-fx-background-color:\\s*#f5f7fa", "-fx-background-color: #121212");
                modified = true;
            } else if (style.contains("-fx-background-color: #fafafa")) {
                newStyle = newStyle.replaceAll("-fx-background-color:\\s*#fafafa", "-fx-background-color: #1a1a1a");
                modified = true;
            } else if (style.contains("-fx-background-color: #f3f4f6")) {
                newStyle = newStyle.replaceAll("-fx-background-color:\\s*#f3f4f6", "-fx-background-color: #1e1e1e");
                modified = true;
            }
            
            // Override text colors for labels (except on gradient backgrounds)
            if (node instanceof javafx.scene.control.Label) {
                if (!style.contains("linear-gradient") && !style.contains("-fx-text-fill: white") && 
                    !style.contains("-fx-text-fill: rgba(255,255,255")) {
                    if (style.contains("-fx-text-fill: #2c3e50") || style.contains("-fx-text-fill: #1f2937") || 
                        style.contains("-fx-text-fill: #495057")) {
                        newStyle = newStyle.replaceAll("-fx-text-fill:\\s*#2c3e50", "-fx-text-fill: #e0e0e0");
                        newStyle = newStyle.replaceAll("-fx-text-fill:\\s*#1f2937", "-fx-text-fill: #e0e0e0");
                        newStyle = newStyle.replaceAll("-fx-text-fill:\\s*#495057", "-fx-text-fill: #e0e0e0");
                        modified = true;
                    }
                }
            }
            
            // Override TextField backgrounds
            if (node instanceof javafx.scene.control.TextField) {
                if (style.contains("-fx-background-color: white") || style.contains("-fx-background-color: #ffffff")) {
                    newStyle = newStyle.replaceAll("-fx-background-color:\\s*white", "-fx-background-color: #2a2a2a");
                    newStyle = newStyle.replaceAll("-fx-background-color:\\s*#ffffff", "-fx-background-color: #2a2a2a");
                    if (!newStyle.contains("-fx-text-fill")) {
                        newStyle += "; -fx-text-fill: #e0e0e0";
                    }
                    modified = true;
                }
            }
            
            if (modified && !newStyle.equals(style)) {
                node.setStyle(newStyle);
            }
        }
        
        // Recursively process children
        if (node instanceof javafx.scene.Parent) {
            javafx.scene.Parent parent = (javafx.scene.Parent) node;
            for (Node child : parent.getChildrenUnmodifiable()) {
                applyDarkThemeStyles(child);
            }
        }
    }
    
    /**
     * Update toggle button icon based on current theme
     */
    public static void updateToggleButton(Button toggleButton) {
        if (toggleButton == null) return;
        toggleButton.setText(isDarkTheme() ? "☀️" : "🌙");
    }
    
    /**
     * Set theme explicitly
     */
    public static void setTheme(String theme) {
        if (LIGHT_THEME.equals(theme) || DARK_THEME.equals(theme)) {
            currentTheme = theme;
            prefs.put(THEME_PREF_KEY, currentTheme);
        }
    }
}

