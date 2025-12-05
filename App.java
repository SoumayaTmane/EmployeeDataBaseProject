package com.userdatabase;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * App.java
 * Main entry point for the JavaFX application.
 * Initializes the DatabaseManager and Controller, and manages the database connection lifecycle.
 */
public class App extends Application {
    
    private DataBaseManager dbManager;
    private Controller controller;

    /**
     * Called by the JavaFX runtime before the application starts.
     * We use this to initialize the DatabaseManager and open the connection.
     */
    @Override
    public void init() {
        dbManager = new DataBaseManager();
        // --- 1. ESTABLISH DATABASE CONNECTION ON STARTUP ---
        dbManager.connect(); 
    }

    /**
     * The main entry point for all JavaFX applications.
     */
    @Override
    public void start(Stage primaryStage) {
        controller = new Controller(primaryStage, dbManager);
        controller.showLoginScreen();
    }

    /**
     * We use this to close the database connection .
     */
    @Override
    public void stop() {
        // --- 2. CLOSE DATABASE CONNECTION ON SHUTDOWN ---
        dbManager.disconnect();
    }

    public static void main(String[] args) {
        launch();
    }
}