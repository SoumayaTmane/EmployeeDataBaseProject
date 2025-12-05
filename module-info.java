
/**
 * Defines the application module and its dependencies.
 */
module com.userdatabase.demo {
    // 1. Required JavaFX Modules
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.base; 

    // 2. Required for Database Connectivity
    requires java.sql; 


    opens com.userdatabase to javafx.fxml, javafx.graphics, javafx.controls;

    exports com.userdatabase;
}