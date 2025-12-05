package com.userdatabase;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;

import java.util.List;

/**
 * Controller.java
 * Manages ALL screens (Login & Dashboard) and handles user interaction logic.
 */
public class Controller {

    private final Stage primaryStage;
    private final DataBaseManager dbManager;
    private Employee currentUser; // Tracks the currently logged-in user

    // UI elements for the dashboard
    private TableView<Employee> employeeTable;
    private final ObservableList<Employee> employeeData = FXCollections.observableArrayList();

    // Search Fields 
    private TextField nameField;
    private TextField dobField;
    private TextField ssnField;
    private TextField empidField;


    public Controller(Stage primaryStage, DataBaseManager dbManager) {
        this.primaryStage = primaryStage;
        this.dbManager = dbManager;
    }

    // =================================================================================
    // PART 1: LOGIN SCREEN LOGIC
    // =================================================================================

    public void showLoginScreen() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));
        grid.setStyle("-fx-background-color: #f7f9fc;");

        Text scenetitle = new Text("Employee Management Login");
        scenetitle.setStyle("-fx-font: 28px 'Arial Black'; -fx-fill: #0077b6;");
        grid.add(scenetitle, 0, 0, 2, 1);

        Label userName = new Label("Employee ID:");
        grid.add(userName, 0, 1);

        TextField userTextField = new TextField();
        userTextField.setPromptText("e.g., 1001");
        grid.add(userTextField, 1, 1);

        Label pw = new Label("SSN (Password):");
        grid.add(pw, 0, 2);

        PasswordField pwBox = new PasswordField();
        pwBox.setPromptText("9-digit SSN");
        grid.add(pwBox, 1, 2);

        Button btn = new Button("Sign in");
        btn.setStyle("-fx-background-color: #0077b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20;");
        btn.setAlignment(Pos.CENTER);
        grid.add(btn, 1, 4);

        final Text actiontarget = new Text();
        actiontarget.setStyle("-fx-fill: red;");
        grid.add(actiontarget, 1, 6);

        btn.setOnAction(e -> {
            String empIdText = userTextField.getText().trim();
            String ssn = pwBox.getText().trim();

            if (empIdText.isEmpty() || ssn.isEmpty()) {
                actiontarget.setText("Please enter both Employee ID and SSN.");
                return;
            }

            try {
                int empId = Integer.parseInt(empIdText);
                actiontarget.setText("Authenticating...");

                // Call the database to get the Employee object
                Employee authenticatedUser = dbManager.authenticateUser(empId, ssn);

                if (authenticatedUser != null) {
                    this.currentUser = authenticatedUser; // Store the logged-in user
                    actiontarget.setText("Login Successful! Redirecting...");

                    if (authenticatedUser.getIsHrAdmin()) {
                        // Redirect HR Admins to the Management Dashboard
                        showUserManagementScreen(); 
                    } else {
                        // Redirect Regular Employees to a basic home screen
                        showEmployeeHomeScreen();
                    }
                } else {
                    actiontarget.setText("Login Failed: Invalid ID or SSN.");
                }

            } catch (NumberFormatException ex) {
                actiontarget.setText("Employee ID must be a number.");
            } catch (Exception ex) {
                actiontarget.setText("Error during login: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        Scene scene = new Scene(grid, 500, 350);
        primaryStage.setTitle("Employee Management System Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // =================================================================================
    // PART 2: HR ADMIN DASHBOARD 
    // =================================================================================

    /**
     * Shows the main User Management screen (The HR Dashboard).
     */
    public void showUserManagementScreen() {
        if (currentUser == null) return; 

        primaryStage.setTitle("EMS Dashboard - Logged In As: " + currentUser.getFirstname());

        BorderPane root = new BorderPane();
        VBox topControls = new VBox(10);
        topControls.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #ffffff;");

        Label titleLabel = new Label("HR Employee Database Panel (Search and Edit)");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0077b6;");

        // --- Search Panel Setup  ---
        GridPane searchGrid = createSearchPanel();
        
        // --- Table View Setup ---
        employeeTable = new TableView<>();
        employeeTable.setStyle("-fx-table-cell-border-color: #ddd; -fx-border-color: #ccc;");
        setupTableColumns();
        employeeTable.setItems(employeeData);
        employeeTable.setPlaceholder(new Label("Use the search bar above or click Refresh to see all data."));

        // --- Buttons ---
        Button refreshButton = new Button("Refresh All Data");
        refreshButton.setStyle("-fx-background-color: #00bcd4; -fx-text-fill: white; -fx-font-weight: bold;");
        refreshButton.setOnAction(e -> loadEmployeeData(null, null, null, null)); // Refresh clears search filters
        
        // Add listener to view/edit details on double-click 
        employeeTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && employeeTable.getSelectionModel().getSelectedItem() != null) {
                Employee selectedEmployee = employeeTable.getSelectionModel().getSelectedItem();
                // This is where we will call showEmployeeDetailsScreen
                System.out.println("HR Admin attempting to view/edit: " + selectedEmployee.getEmpid());
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Next: Implement detailed edit screen for Employee ID " + selectedEmployee.getEmpid());
                alert.setTitle("Feature Pending");
                alert.setHeaderText(null);
                alert.showAndWait();
            }
        });

        Button logoutButton = new Button("Logout (" + currentUser.getFirstname() + ")");
        logoutButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutButton.setOnAction(e -> {
            this.currentUser = null; 
            showLoginScreen();
        });

        HBox buttonBar = new HBox(10, refreshButton, logoutButton);
        buttonBar.setPadding(new Insets(0, 0, 10, 0));
        buttonBar.setAlignment(Pos.CENTER_LEFT);

        topControls.getChildren().addAll(titleLabel, searchGrid, buttonBar);
        root.setTop(topControls);
        root.setCenter(employeeTable);
        
        // Load all data on initial screen load
        loadEmployeeData(null, null, null, null); 

        Scene scene = new Scene(root, 1100, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    /**
     * Creates the search input grid for HR Admin.
     */
    private GridPane createSearchPanel() {
        GridPane searchGrid = new GridPane();
        searchGrid.setHgap(10);
        searchGrid.setVgap(5);
        searchGrid.setPadding(new Insets(10));
        searchGrid.setStyle("-fx-border-color: #0077b6; -fx-border-radius: 5; -fx-background-color: #e6f3ff;");
        
        // Initialize fields
        nameField = new TextField();
        nameField.setPromptText("Name (First or Last)");
        dobField = new TextField();
        dobField.setPromptText("DOB (YYYY-MM-DD)");
        ssnField = new TextField();
        ssnField.setPromptText("SSN");
        empidField = new TextField();
        empidField.setPromptText("Employee ID");

        // Add Labels and Fields
        searchGrid.add(new Label("Name:"), 0, 0);
        searchGrid.add(nameField, 1, 0);
        
        searchGrid.add(new Label("DOB:"), 2, 0);
        searchGrid.add(dobField, 3, 0);
        
        searchGrid.add(new Label("SSN:"), 4, 0);
        searchGrid.add(ssnField, 5, 0);
        
        searchGrid.add(new Label("EmpID:"), 6, 0);
        searchGrid.add(empidField, 7, 0);

        Button searchButton = new Button("Search Employees");
        searchButton.setStyle("-fx-background-color: #0077b6; -fx-text-fill: white; -fx-font-weight: bold;");
        searchGrid.add(searchButton, 8, 0);
        
        // Search Action Logic
        searchButton.setOnAction(e -> {
            // Get values from fields
            String name = nameField.getText().trim();
            String dob = dobField.getText().trim();
            String ssn = ssnField.getText().trim();
            Integer empid = null;

            // Handle Employee ID parsing
            try {
                if (!empidField.getText().trim().isEmpty()) {
                    empid = Integer.parseInt(empidField.getText().trim());
                }
            } catch (NumberFormatException ex) {
                // Display error message for invalid ID format
                Alert alert = new Alert(Alert.AlertType.ERROR, "Employee ID must be a valid number.", ButtonType.OK);
                alert.setTitle("Input Error");
                alert.showAndWait();
                return;
            }
            
            // Execute search
            loadEmployeeData(name, dob, ssn, empid);
        });

        return searchGrid;
    }

    @SuppressWarnings("unchecked")
    private void setupTableColumns() {
        
        TableColumn<Employee, Number> idCol = new TableColumn<>("Employee ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("empid")); 
        idCol.setMinWidth(100);

        TableColumn<Employee, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getFirstname() + " " + cellData.getValue().getLastname())
        );
        nameCol.setMinWidth(250);
        
        TableColumn<Employee, Boolean> adminCol = new TableColumn<>("HR Admin");
        adminCol.setCellValueFactory(new PropertyValueFactory<>("isHrAdmin")); 
        adminCol.setMinWidth(100);

        employeeTable.getColumns().addAll(idCol, nameCol, adminCol);
    }

    /**
     * Fetches data using the search method and updates the TableView.
     */
    private void loadEmployeeData(String name, String dob, String ssn, Integer empid) {
        employeeData.clear();
        try {
            List<Employee> employees = dbManager.searchEmployees(name, dob, ssn, empid);
            employeeData.addAll(employees);
            System.out.println("Loaded " + employees.size() + " employee records from DB based on search criteria.");
        } catch (Exception e) {
            System.err.println("Failed to load employee data during search/refresh.");
            e.printStackTrace();
        }
    }

    // =================================================================================
    // PART 3: REGULAR EMPLOYEE HOME SCREEN LOGIC (Requirement 3)
    // =================================================================================

    /**
     * Shows a limited home screen for non-HR Admin employees, displaying their details.
     */
    public void showEmployeeHomeScreen() {
        if (currentUser == null) return; 
        
        // Fetch the full employee details immediately after login
        Employee fullEmployee = dbManager.getEmployeeDetails(currentUser.getEmpid());
        if (fullEmployee == null) {
             // Handle case where detailed lookup fails
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not load detailed employee data.");
            alert.showAndWait();
            showLoginScreen();
            return;
        }
        // Update currentUser with the full data for binding
        this.currentUser = fullEmployee; 

        primaryStage.setTitle("EMS Home - Employee Profile: " + currentUser.getFirstname());

        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f7f9fc;");
        
        Label welcomeLabel = new Label("Welcome, " + currentUser.getFirstname() + "!");
        welcomeLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #0077b6;");

        // --- Profile Display Grid (Requirement 3: VIeWING) ---
        GridPane profileGrid = new GridPane();
        profileGrid.setHgap(15);
        profileGrid.setVgap(10);
        profileGrid.setPadding(new Insets(20));
        profileGrid.setStyle("-fx-border-color: #ccc; -fx-border-radius: 8; -fx-background-color: #ffffff;");
        profileGrid.setMaxWidth(500);
        
        int row = 0;
        
        // Helper function to create a read-only field
        StringBinding fullNameBinding = Bindings.createStringBinding(
            () -> currentUser.getFirstname() + " " + currentUser.getLastname(),
            currentUser.firstnameProperty(), currentUser.lastnameProperty()
        );
        
        profileGrid.add(new Label("Employee ID:"), 0, row);
        profileGrid.add(new Label(String.valueOf(currentUser.getEmpid())), 1, row++);

        profileGrid.add(new Label("Full Name:"), 0, row);
        profileGrid.add(new Label(fullNameBinding.get()), 1, row++);
        
        profileGrid.add(new Label("DOB:"), 0, row);
        profileGrid.add(new Label(currentUser.getDob()), 1, row++);

        profileGrid.add(new Label("Job Title:"), 0, row);
        profileGrid.add(new Label(currentUser.getJobTitle()), 1, row++);

        profileGrid.add(new Label("Division:"), 0, row);
        profileGrid.add(new Label(currentUser.getDivision()), 1, row++);

        profileGrid.add(new Label("Status:"), 0, row);
        profileGrid.add(new Label(currentUser.getEmployeeStatus()), 1, row++);

        // Salary is shown for now; it will be restricted later if necessary.
        profileGrid.add(new Label("Annual Salary:"), 0, row);
        profileGrid.add(new Label(String.format("$%.2f", currentUser.getSalary())), 1, row++);
        
        // --- Logout Button ---
        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(e -> {
            this.currentUser = null;
            showLoginScreen();
        });
        logoutButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 30;");

        root.getChildren().addAll(welcomeLabel, profileGrid, logoutButton);
        
        Scene scene = new Scene(root, 650, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}