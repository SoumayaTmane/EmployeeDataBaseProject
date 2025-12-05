package com.userdatabase;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * UserData.java
 * Model class (JavaFX Bean) to hold employee data retrieved from the database.
 * This MUST use JavaFX properties (SimpleStringProperty, etc.) for the TableView 
 * to automatically detect and display the data.
 */
public class UserData {
    // Using SimpleXXXProperty is CRITICAL for JavaFX TableView binding
    private final SimpleIntegerProperty id;
    private final SimpleStringProperty name;
    private final SimpleStringProperty email;

    /**
     * Constructor used by the DataBaseManager when retrieving records.
     */
    public UserData(int id, String name, String email) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.email = new SimpleStringProperty(email);
    }

    // ---  Getters for TableView PropertyValueFactory ---
    
    // The TableView uses these methods to read the values for display.
    public int getId() {
        return id.get();
    }

    public String getName() {
        return name.get();
    }

    public String getEmail() {
        return email.get();
    }

    // --- Property Accessors ( for JavaFX binding) ---
    
    // These methods allow the TableView to observe changes in the data.
    public SimpleIntegerProperty idProperty() {
        return id;
    }

    public SimpleStringProperty nameProperty() {
        return name;
    }

    public SimpleStringProperty emailProperty() {
        return email;
    }

    @Override
    public String toString() {
        return String.format("[ID: %d] Name: %s, Email: %s", id.get(), name.get(), email.get());
    }
}