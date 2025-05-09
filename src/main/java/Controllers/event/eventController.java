package Controllers.event;

import Models.Event;
import Services.EventService;
import Utils.MapUtils;
import Utils.AnimeThemeUtils;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;

public class eventController implements Initializable {

    @FXML
    private FlowPane eventsContainer;
    
    @FXML
    private TextField searchField;
    
    @FXML
    private ComboBox<String> filterComboBox;
    
    private EventService eventService;
    private List<Event> allEvents;
    private ObservableList<Event> filteredEvents;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        eventService = new EventService();
        
        // Initialize the combo box for filtering
        try {
            loadEvents();
            initializeFilterCombo();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load events", e.getMessage());
        }
        
        // Add a listener to the search field for real-time filtering
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterEvents();
        });
        
        // Add a listener to the filter combo box
        filterComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            filterEvents();
        });
    }
    
    private void loadEvents() throws SQLException {
        allEvents = eventService.findAll();
        filteredEvents = FXCollections.observableArrayList(allEvents);
        displayEvents(filteredEvents);
    }
    
    private void initializeFilterCombo() {
        // Extract unique event types for the filter combo box
        Set<String> eventTypes = new HashSet<>();
        eventTypes.add("All Types");
        
        for (Event event : allEvents) {
            eventTypes.add(event.getType_evenement());
        }
        
        ObservableList<String> types = FXCollections.observableArrayList(eventTypes);
        filterComboBox.setItems(types);
        filterComboBox.getSelectionModel().selectFirst();
    }
    
    private void filterEvents() {
        String searchText = searchField.getText().toLowerCase();
        String selectedType = filterComboBox.getSelectionModel().getSelectedItem();
        
        filteredEvents.clear();
        
        // Apply filters
        filteredEvents.addAll(allEvents.stream()
                .filter(event -> (selectedType == null || selectedType.equals("All Types") || event.getType_evenement().equals(selectedType)))
                .filter(event -> event.getTitre().toLowerCase().contains(searchText) || 
                                event.getDescription().toLowerCase().contains(searchText) ||
                                event.getLieu().toLowerCase().contains(searchText))
                .collect(Collectors.toList()));
        
        displayEvents(filteredEvents);
    }
    
    private void displayEvents(List<Event> events) {
        eventsContainer.getChildren().clear();
        
        if (events.isEmpty()) {
            Label noEventsLabel = new Label("No events found");
            noEventsLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: white;");
            eventsContainer.getChildren().add(noEventsLabel);
            return;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a");
        
        for (Event event : events) {
            // Create card container
            VBox eventCard = new VBox();
            eventCard.getStyleClass().add("event-card");
            eventCard.setSpacing(10);
            eventCard.setPrefWidth(300);
            eventCard.setMaxWidth(300);
            eventCard.setMinHeight(400);
            
            // Event title
            Label titleLabel = new Label(event.getTitre());
            titleLabel.getStyleClass().add("event-header");
            titleLabel.setWrapText(true);
            
            // Detect anime theme
            AnimeThemeUtils.AnimeTheme theme = AnimeThemeUtils.detectTheme(event.getTitre());
            
            // Event type badge with anime theme if detected
            HBox badgeBox = new HBox();
            badgeBox.setAlignment(Pos.CENTER_LEFT);
            if (theme != null) {
                Label iconLabel = new Label(theme.getIcon());
                iconLabel.getStyleClass().add("anime-badge");
                iconLabel.setStyle(String.format("-fx-background-color: %s; -fx-font-size: 38px; -fx-padding: 10 20;", theme.getColor().toString().replace("0x", "#")));
                Label nameLabel = new Label(theme.getName());
                nameLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #fff; -fx-padding: 0 0 0 10;");
                badgeBox.getChildren().addAll(iconLabel, nameLabel);
            } else {
                Label typeLabel = new Label(event.getType_evenement());
                typeLabel.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white; -fx-padding: 5 10; -fx-background-radius: 5;");
                badgeBox.getChildren().add(typeLabel);
            }
            // Header with title and type
            VBox headerBox = new VBox(5, titleLabel, badgeBox);
            headerBox.setAlignment(Pos.TOP_LEFT);
            
            // Event details
            Label dateLabel = new Label("📅 " + formatter.format(event.getDate()));
            dateLabel.getStyleClass().add("event-info");
            dateLabel.setWrapText(true);
            
            // Location with map button
            HBox locationBox = new HBox(10);
            locationBox.setAlignment(Pos.CENTER_LEFT);
            
            Label locationLabel = new Label("📍 " + event.getLieu());
            locationLabel.getStyleClass().add("event-info");
            locationLabel.setWrapText(true);
            locationLabel.setMaxWidth(200);
            
            Button mapButton = new Button("🗺️");
            mapButton.getStyleClass().addAll("map-button", "event-button");
            mapButton.setTooltip(new Tooltip("View on Map"));
            mapButton.setOnAction(e -> MapUtils.openLocationInMap(event.getLieu()));
            
            locationBox.getChildren().addAll(locationLabel, mapButton);
            
            Label participantsLabel = new Label("👥 " + event.getNbr_participant() + " participants");
            participantsLabel.getStyleClass().add("event-info");
            
            // Event description
            Label descriptionLabel = new Label(event.getDescription());
            descriptionLabel.getStyleClass().add("event-description");
            descriptionLabel.setWrapText(true);
            descriptionLabel.setMaxHeight(60);
            
            // Collection progress with anime theme
            double progress = 0;
            try {
                progress = eventService.getCollectionProgressPercentage(event.getId());
            } catch (SQLException e) {
                System.err.println("Failed to get collection progress: " + e.getMessage());
            }
            
            Label goalLabel = new Label(String.format("Collection Goal: $%.2f", event.getCollect_objectif()));
            goalLabel.getStyleClass().add("event-info");
            
            // Create themed progress bar
            HBox progressBox = new HBox(10);
            progressBox.setAlignment(Pos.CENTER_LEFT);
            
            ProgressBar progressBar = new ProgressBar(progress / 100);
            progressBar.getStyleClass().add("anime-progress-bar");
            if (progress > 100) {
                progressBar.getStyleClass().add("exceeded");
            }
            
            // Add theme-specific progress icon if available
            if (theme != null) {
                Label progressIcon = new Label(theme.getProgressIcon());
                progressIcon.getStyleClass().add("progress-icon");
                progressBox.getChildren().add(progressIcon);
            }
            
            progressBox.getChildren().add(progressBar);
            
            Label progressLabel = new Label(String.format("%.1f%% Collected", progress));
            progressLabel.getStyleClass().addAll("event-info", "progress-text");
            progressBox.getChildren().add(progressLabel);
            
            // Action buttons
            Button viewButton = new Button("View Details");
            viewButton.getStyleClass().add("event-button");
            viewButton.setOnAction(e -> handleViewEvent(event));
            
            Button donateButton = new Button("Donate");
            donateButton.getStyleClass().add("event-button");
            donateButton.setOnAction(e -> handleDonate(event));
            
            Button deleteButton = new Button("Delete");
            deleteButton.getStyleClass().add("event-button");
            deleteButton.setStyle("-fx-background-color: #e74c3c;");
            deleteButton.setOnAction(e -> handleDeleteEvent(event));
            
            VBox buttonsBox = new VBox(5, viewButton, donateButton, deleteButton);
            buttonsBox.setAlignment(Pos.CENTER);
            
            // Add all components to the card
            eventCard.getChildren().addAll(
                    headerBox,
                    dateLabel,
                    locationBox,
                    participantsLabel,
                    descriptionLabel,
                    goalLabel,
                    progressBox,
                    buttonsBox
            );
            
            eventsContainer.getChildren().add(eventCard);
        }
    }
    
    @FXML
    private void handleSearch() {
        filterEvents();
    }
    
    @FXML
    private void navigateToAddEvent() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/addevent.fxml"));
            Parent root = loader.load();
            
            // Get the controller and set up callback
            addeventController controller = loader.getController();
            controller.setOnEventSavedCallback(() -> {
                try {
                    loadEvents();
                } catch (SQLException e) {
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to reload events", e.getMessage());
                }
            });
            
            // Find the contentArea in the parent scene
            StackPane contentArea = (StackPane) eventsContainer.getScene().lookup("#contentArea");
            if (contentArea != null) {
                contentArea.getChildren().clear();
                contentArea.getChildren().add(root);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to navigate to Add Event page", e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleViewEvent(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/show details.fxml"));
            Parent root = loader.load();
            
            // Get the controller and pass the event
            showdetailsController controller = loader.getController();
            controller.setEvent(event);
            
            // Find the contentArea in the parent scene
            StackPane contentArea = (StackPane) eventsContainer.getScene().lookup("#contentArea");
            if (contentArea != null) {
                contentArea.getChildren().clear();
                contentArea.getChildren().add(root);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to navigate to View Event page", e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleDonate(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/donationadd.fxml"));
            Parent root = loader.load();
            
            // Get the controller and pass the event
            adddonationController controller = loader.getController();
            controller.setEvent(event);
            
            // Find the contentArea in the parent scene
            StackPane contentArea = (StackPane) eventsContainer.getScene().lookup("#contentArea");
            if (contentArea != null) {
                contentArea.getChildren().clear();
                contentArea.getChildren().add(root);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to navigate to Donation page", e.getMessage());
        }
    }
    
    private void handleDeleteEvent(Event event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Deletion");
        confirmAlert.setHeaderText("Delete Event");
        confirmAlert.setContentText("Are you sure you want to delete the event \"" + event.getTitre() + "\"? This action cannot be undone and will delete all related donations.");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    eventService.delete(event);
                    refreshEvents();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Event Deleted", 
                            "The event and all related donations have been successfully deleted.");
                } catch (SQLException e) {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete event", 
                            "Database error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }
    
    private void showAlert(Alert.AlertType alertType, String title, String header, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    // Method to refresh the event list (can be called from outside)
    public void refreshEvents() {
        try {
            loadEvents();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to refresh events", e.getMessage());
        }
    }
}
