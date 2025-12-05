package com.userdatabase;

import javafx.beans.property.*;
//to translate raw data from MySQL into structured, usable, and displayable objects for the JavaFX dashboard.
public class Employee {
    private final IntegerProperty empid;
    private final StringProperty firstname;
    private final StringProperty lastname;
    private final StringProperty ssn;
    private final BooleanProperty isHrAdmin;

    public Employee(int empid, String firstname, String lastname, String ssn, boolean isHrAdmin) {
        this.empid = new SimpleIntegerProperty(empid);
        this.firstname = new SimpleStringProperty(firstname);
        this.lastname = new SimpleStringProperty(lastname);
        this.ssn = new SimpleStringProperty(ssn);
        this.isHrAdmin = new SimpleBooleanProperty(isHrAdmin);
    }

    // ---  Accessors (Used by JavaFX TableView) ---

    public IntegerProperty empidProperty() {
        return empid;
    }

    public StringProperty firstnameProperty() {
        return firstname;
    }
    
    public String getFirstname() {
        return firstname.get();
    }

    public StringProperty lastnameProperty() {
        return lastname;
    }

    public String getLastname() {
        return lastname.get();
    }
    
    public StringProperty ssnProperty() {
        return ssn;
    }

    public BooleanProperty isHrAdminProperty() {
        return isHrAdmin;
    }
    
    // --- Getters for Non-Property Use  ---
    public int getEmpid() {
        return empid.get();
    }
    
    public String getSsn() {
        return ssn.get();
    }
}