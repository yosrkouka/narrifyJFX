package Controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.User;
import services.UserService;
import utils.Session;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class statcontroller {

    @FXML private Label viewTitle;
    @FXML private TextField searchField;
    @FXML private Button searchBtn;
    
    // Navigation buttons
    @FXML private Button dashboardBtn;
    @FXML private Button usersBtn;
    @FXML private Button analyticsBtn;
    @FXML private Button settingsBtn;
    @FXML private Button logoutBtn;
    
    // Dashboard cards
    @FXML private Label totalUsersValue;
    @FXML private Label activeUsersValue;
    @FXML private Label newUsersValue;
    @FXML private Label contentValue;
    
    // Charts
    @FXML private LineChart<String, Number> userActivityChart;
    @FXML private PieChart userRolesChart;
    @FXML private BarChart<String, Number> popularContentChart;
    
    // Users table
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> idCol;
    @FXML private TableColumn<User, String> nameCol;
    @FXML private TableColumn<User, String> emailCol;
    @FXML private TableColumn<User, String> roleCol;
    @FXML private TableColumn<User, String> phoneCol;
    @FXML private TableColumn<User, Void> actionsCol;
    @FXML private ComboBox<String> roleFilter;
    
    // View containers
    @FXML private VBox usersTableContainer;
    @FXML private VBox analyticsContainer;
    @FXML private VBox settingsContainer;
    
    // Settings
    @FXML private TextField systemNameField;
    @FXML private ComboBox<String> emailNotifCombo;
    @FXML private ComboBox<String> themeCombo;
    
    // Services
    private final UserService userService = new UserService();
    private ObservableList<User> allUsers = FXCollections.observableArrayList();
    
    @FXML
    public void initialize() {
        // Initialize components
        setupRoleFilter();
        setupUserTable();
        setupCharts();
        loadDashboardData();
        setupSettings();
    }
    
    private void setupRoleFilter() {
        roleFilter.getItems().addAll("All Roles", "admin", "reader", "author");
        roleFilter.setValue("All Roles");
        roleFilter.setOnAction(event -> filterUsersByRole());
    }
    
    private void setupUserTable() {
        // Set up table columns
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getNom() + " " + cellData.getValue().getLastname()));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("numTel"));
        
        // Add action buttons to the table
        setupActionColumn();
        
        // Load users data
        loadUsers();
    }
    
    private void setupActionColumn() {
        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox pane = new HBox(5, editBtn, deleteBtn);
            
            {
                // Style buttons
                editBtn.getStyleClass().add("secondary-button");
                deleteBtn.getStyleClass().add("secondary-button");
                editBtn.setStyle("-fx-font-size: 10px; -fx-padding: 2 5;");
                deleteBtn.setStyle("-fx-font-size: 10px; -fx-padding: 2 5;");
                pane.setPadding(new Insets(5));
                
                // Set up button actions
                editBtn.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    showEditUserDialog(user);
                });
                
                deleteBtn.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    showDeleteConfirmation(user);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }
    
    private void loadUsers() {
        try {
            allUsers = FXCollections.observableArrayList(userService.getAll());
            usersTable.setItems(allUsers);
        } catch (Exception e) {
            showErrorAlert("Error loading users", e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void filterUsersByRole() {
        String selectedRole = roleFilter.getValue();
        
        if (selectedRole.equals("All Roles")) {
            usersTable.setItems(allUsers);
        } else {
            ObservableList<User> filteredUsers = allUsers.stream()
                .filter(user -> user.getRole().equals(selectedRole))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
            usersTable.setItems(filteredUsers);
        }
    }
    
    private void setupCharts() {
        // Prepare charts for data
        userActivityChart.setAnimated(false);
        userRolesChart.setAnimated(false);
        popularContentChart.setAnimated(false);
    }
    
    private void loadDashboardData() {
        loadUserStats();
        loadActivityChart();
        loadUserRolesChart();
        loadPopularContentChart();
    }
    
    private void loadUserStats() {
        try {
            List<User> users = userService.getAll();
            
            // Total users
            totalUsersValue.setText(String.valueOf(users.size()));
            
            // Active users (this is a mock value since we don't track active status)
            int activeCount = (int) (users.size() * 0.7); // Assuming 70% are active
            activeUsersValue.setText(String.valueOf(activeCount));
            
            // New users (mock data - users added this month)
            int newUsersCount = (int) (users.size() * 0.2); // Assuming 20% are new
            newUsersValue.setText(String.valueOf(newUsersCount));
            
            // Content items (mock data)
            contentValue.setText("125");
        } catch (Exception e) {
            showErrorAlert("Error loading stats", e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadActivityChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Active Users");
        
        // Add mock data for last 7 days
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");
        LocalDate today = LocalDate.now();
        
        Random random = new Random();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            series.getData().add(new XYChart.Data<>(date.format(formatter), 
                    random.nextInt(20) + 30)); // Random data between 30-50
        }
        
        userActivityChart.getData().clear();
        userActivityChart.getData().add(series);
    }
    
    private void loadUserRolesChart() {
        try {
            List<User> users = userService.getAll();
            
            // Count users by role
            Map<String, Integer> roleCounts = new HashMap<>();
            for (User user : users) {
                String role = user.getRole();
                roleCounts.put(role, roleCounts.getOrDefault(role, 0) + 1);
            }
            
            // Create pie chart data
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            for (Map.Entry<String, Integer> entry : roleCounts.entrySet()) {
                pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }
            
            userRolesChart.setData(pieChartData);
            
        } catch (Exception e) {
            showErrorAlert("Error loading role chart", e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadPopularContentChart() {
        // Mock data for popular content
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Views");
        
        series.getData().add(new XYChart.Data<>("Article 1", 150));
        series.getData().add(new XYChart.Data<>("Article 2", 120));
        series.getData().add(new XYChart.Data<>("Article 3", 90));
        series.getData().add(new XYChart.Data<>("Article 4", 80));
        series.getData().add(new XYChart.Data<>("Article 5", 60));
        
        popularContentChart.getData().clear();
        popularContentChart.getData().add(series);
    }
    
    private void setupSettings() {
        // Initialize settings
        systemNameField.setText("Narrify Content Platform");
        
        emailNotifCombo.getItems().addAll("Enabled", "Disabled");
        emailNotifCombo.setValue("Enabled");
        
        themeCombo.getItems().addAll("Light Theme", "Dark Theme");
        themeCombo.setValue("Light Theme");
    }
    
    @FXML
    private void showDashboard() {
        viewTitle.setText("Dashboard Overview");
        
        // Show/hide containers
        usersTableContainer.setVisible(true);
        analyticsContainer.setVisible(false);
        settingsContainer.setVisible(false);
        
        // Set active button
        setActiveNavButton(dashboardBtn);
    }
    
    @FXML
    private void showUsers() {
        viewTitle.setText("User Management");
        
        // Show/hide containers
        usersTableContainer.setVisible(true);
        analyticsContainer.setVisible(false);
        settingsContainer.setVisible(false);
        
        // Set active button
        setActiveNavButton(usersBtn);
    }
    
    @FXML
    private void showAnalytics() {
        viewTitle.setText("Analytics");
        
        // Show/hide containers
        usersTableContainer.setVisible(false);
        analyticsContainer.setVisible(true);
        settingsContainer.setVisible(false);
        
        // Set active button
        setActiveNavButton(analyticsBtn);
    }
    
    @FXML
    private void showSettings() {
        viewTitle.setText("System Settings");
        
        // Show/hide containers
        usersTableContainer.setVisible(false);
        analyticsContainer.setVisible(false);
        settingsContainer.setVisible(true);
        
        // Set active button
        setActiveNavButton(settingsBtn);
    }
    
    private void setActiveNavButton(Button activeButton) {
        // Remove active class from all buttons
        dashboardBtn.getStyleClass().remove("active-nav-button");
        usersBtn.getStyleClass().remove("active-nav-button");
        analyticsBtn.getStyleClass().remove("active-nav-button");
        settingsBtn.getStyleClass().remove("active-nav-button");
        
        // Add active class to the active button
        activeButton.getStyleClass().add("active-nav-button");
    }
    
    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().toLowerCase().trim();
        
        if (searchTerm.isEmpty()) {
            usersTable.setItems(allUsers);
            return;
        }
        
        ObservableList<User> filteredUsers = allUsers.stream()
            .filter(user -> 
                user.getNom().toLowerCase().contains(searchTerm) ||
                user.getLastname().toLowerCase().contains(searchTerm) ||
                user.getEmail().toLowerCase().contains(searchTerm) ||
                user.getRole().toLowerCase().contains(searchTerm))
            .collect(Collectors.toCollection(FXCollections::observableArrayList));
        
        usersTable.setItems(filteredUsers);
    }
    
    @FXML
    private void showAddUserForm() {
        // This would open a modal dialog to add a new user
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Add User");
        alert.setHeaderText("Add New User");
        alert.setContentText("This feature is coming soon!");
        alert.showAndWait();
    }
    
    private void showEditUserDialog(User user) {
        // This would open a modal dialog to edit a user
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Edit User");
        alert.setHeaderText("Edit User: " + user.getNom() + " " + user.getLastname());
        alert.setContentText("This feature is coming soon!");
        alert.showAndWait();
    }
    
    private void showDeleteConfirmation(User user) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete User");
        alert.setHeaderText("Delete User: " + user.getNom() + " " + user.getLastname());
        alert.setContentText("Are you sure you want to delete this user? This action cannot be undone.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (userService.delete(user)) {
                    allUsers.remove(user);
                    usersTable.refresh();
                    
                    // Refresh dashboard data
                    loadDashboardData();
                    
                    showSuccessAlert("User deleted successfully!");
                } else {
                    showErrorAlert("Delete Failed", "Could not delete the user.");
                }
            } catch (Exception e) {
                showErrorAlert("Delete Error", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    @FXML
    private void saveSettings() {
        // This would save the settings to a configuration file or database
        showSuccessAlert("Settings saved successfully!");
    }
    
    @FXML
    private void resetSettings() {
        // Reset settings to default
        systemNameField.setText("Narrify Content Platform");
        emailNotifCombo.setValue("Enabled");
        themeCombo.setValue("Light Theme");
        
        showSuccessAlert("Settings reset to default!");
    }
    
    @FXML
    private void handleLogout() {
        try {
            // Clear the session
            Session.clearSession();
            
            // Load the login page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();
            
            Stage loginStage = new Stage();
            loginStage.setTitle("Login");
            loginStage.setScene(new Scene(root));
            
            // Close the current stage
            Stage currentStage = (Stage) logoutBtn.getScene().getWindow();
            currentStage.close();
            
            // Show the login stage
            loginStage.show();
        } catch (IOException e) {
            showErrorAlert("Logout Error", e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showSuccessAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
