package com.example.demo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Load login screen FXML
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("fxml/login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        // Set up main window
        stage.setTitle("Harvest - Login");
        stage.setResizable(true);
        stage.setScene(scene);
        
        // Apply CSS styles
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        
        // Initialize theme but DON'T apply to login screen - login detection will skip it
        ThemeManager.initialize();
        // Login screen will be detected by styleClass="login-root" and theme will be skipped
        ThemeManager.applyTheme(scene);
        
        stage.show();
    }
}