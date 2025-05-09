package Controllers.event;

import Models.Donation;
import Models.Event;
import Services.EventService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.List;
import java.util.ArrayList;

public class showdetailsController implements Initializable {

    @FXML
    private Button backButton;
    
    @FXML
    private Circle statusIndicator;
    
    @FXML
    private Label statusLabel;
    
    @FXML
    private Label eventTitle;
    
    @FXML
    private Label eventTypeLabel;
    
    @FXML
    private Label dateTimeLabel;
    
    @FXML
    private Label locationLabel;
    
    @FXML
    private Label participantsLabel;
    
    @FXML
    private Label goalLabel;
    
    @FXML
    private Label progressLabel;
    
    @FXML
    private ProgressBar fundingProgress;
    
    @FXML
    private Button donateButton;
    
    @FXML
    private Label descriptionLabel;
    
    @FXML
    private VBox donationsContainer;
    
    @FXML
    private Label noDonationsLabel;
    
    private Event currentEvent;
    private EventService eventService;
    
    // Formatters
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a");
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.FRANCE);
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        eventService = new EventService();
        
        // Set the CSS class for the status indicator programmatically
        // Will be updated when the event is loaded
    }
    
    /**
     * Load and display the event details
     * @param eventId The ID of the event to display
     */
    public void loadEvent(int eventId) {
        try {
            currentEvent = eventService.findById(eventId);
            if (currentEvent == null) {
                showAlert(Alert.AlertType.ERROR, "Error", "Event not found");
                return;
            }
            
            displayEventDetails();
            
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load event: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Set and display the current event
     * @param event The event to display
     */
    public void setEvent(Event event) {
        this.currentEvent = event;
        
        // If we have an event to display, show its details
        if (currentEvent != null) {
            try {
                // Make sure we have the latest data including donations
                if (currentEvent.getId() > 0) {
                    eventService.loadDonationsForEvent(currentEvent);
                }
                
                // Display the event details
                displayEventDetails();
                
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load event details: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Update the UI with the current event details
     */
    private void displayEventDetails() {
        // Basic event details
        eventTitle.setText(currentEvent.getTitre());
        eventTypeLabel.setText(currentEvent.getType_evenement());
        dateTimeLabel.setText(dateFormatter.format(currentEvent.getDate()));
        locationLabel.setText(currentEvent.getLieu());
        participantsLabel.setText(currentEvent.getNbr_participant() + " participants");
        descriptionLabel.setText(currentEvent.getDescription());
        
        // Funding goals and progress
        try {
            double collectionGoal = currentEvent.getCollect_objectif();
            double collectedAmount = eventService.getCollectionProgress(currentEvent.getId());
            double progressPercentage = eventService.getCollectionProgressPercentage(currentEvent.getId());
            
            goalLabel.setText(currencyFormat.format(collectionGoal));
            progressLabel.setText(currencyFormat.format(collectedAmount) + " (" + String.format("%.1f", progressPercentage) + "%)");
            fundingProgress.setProgress(progressPercentage / 100.0);
            
            // Set the proper status
            updateEventStatus();
            
            // Display donations
            displayDonations();
            
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load collection progress: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Update the event status indicator and label
     */
    private void updateEventStatus() {
        LocalDateTime now = LocalDateTime.now();
        
        if (currentEvent.getDate().isAfter(now)) {
            // Upcoming event
            statusIndicator.setFill(Color.web("#4caf50"));
            statusLabel.setText("UPCOMING");
            statusLabel.setTextFill(Color.web("#4caf50"));
        } else {
            // Past event
            statusIndicator.setFill(Color.web("#ff9800"));
            statusLabel.setText("COMPLETED");
            statusLabel.setTextFill(Color.web("#ff9800"));
        }
        
        // Check funding status
        try {
            double progressPercentage = eventService.getCollectionProgressPercentage(currentEvent.getId());
            
            if (progressPercentage >= 100) {
                // Funding goal reached
                fundingProgress.setStyle("-fx-accent: #4caf50;");
            } else if (progressPercentage >= 75) {
                // Almost there
                fundingProgress.setStyle("-fx-accent: #8bc34a;");
            } else if (progressPercentage >= 50) {
                // Halfway there
                fundingProgress.setStyle("-fx-accent: #cddc39;");
            } else if (progressPercentage >= 25) {
                // Some progress
                fundingProgress.setStyle("-fx-accent: #ffeb3b;");
            } else {
                // Just started
                fundingProgress.setStyle("-fx-accent: #ff9800;");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Display the donations for the current event
     */
    private void displayDonations() {
        donationsContainer.getChildren().clear();
        
        if (currentEvent.getDonations() == null || currentEvent.getDonations().isEmpty()) {
            noDonationsLabel.setVisible(true);
            return;
        }
        
        noDonationsLabel.setVisible(false);
        DateTimeFormatter donationFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a");
        
        // Sort donations by amount in descending order
        List<Donation> sortedDonations = new ArrayList<>(currentEvent.getDonations());
        sortedDonations.sort((d1, d2) -> Double.compare(d2.getMontant(), d1.getMontant()));
        
        for (int i = 0; i < sortedDonations.size(); i++) {
            Donation donation = sortedDonations.get(i);
            
            // Create a donation item
            VBox donationItem = new VBox(5);
            donationItem.getStyleClass().add("donation-item");
            
            // Amount and type with medal for top 3
            HBox topRow = new HBox(10);
            topRow.setAlignment(Pos.CENTER_LEFT);
            
            // Add medal for top 3 donors
            if (i < 3) {
                Label medalLabel = new Label();
                medalLabel.getStyleClass().add("medal-label");
                switch (i) {
                    case 0:
                        medalLabel.setText("🥇"); // Gold medal
                        medalLabel.getStyleClass().add("gold-medal");
                        break;
                    case 1:
                        medalLabel.setText("🥈"); // Silver medal
                        medalLabel.getStyleClass().add("silver-medal");
                        break;
                    case 2:
                        medalLabel.setText("🥉"); // Bronze medal
                        medalLabel.getStyleClass().add("bronze-medal");
                        break;
                }
                topRow.getChildren().add(medalLabel);
            }
            
            Label amountLabel = new Label(currencyFormat.format(donation.getMontant()));
            amountLabel.getStyleClass().add("donation-amount");
            
            Label typeLabel = new Label("(" + donation.getType_don() + ")");
            typeLabel.getStyleClass().add("donation-type");
            
            Label dateLabel = new Label(donationFormatter.format(donation.getDate_don()));
            dateLabel.getStyleClass().add("donation-date");
            HBox.setHgrow(dateLabel, Priority.ALWAYS);
            dateLabel.setAlignment(Pos.CENTER_RIGHT);
            
            topRow.getChildren().addAll(amountLabel, typeLabel, dateLabel);
            
            // Message
            Label messageLabel = new Label(donation.getMessage());
            messageLabel.getStyleClass().add("donation-message");
            messageLabel.setWrapText(true);
            
            // Add all to the donation item
            donationItem.getChildren().addAll(topRow, messageLabel);
            
            // Add to the container
            donationsContainer.getChildren().add(donationItem);
            VBox.setMargin(donationItem, new Insets(0, 0, 10, 0));
        }
    }
    
    /**
     * Navigate back to the events list
     */
    @FXML
    private void onBackButtonClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/listevent.fxml"));
            Parent root = loader.load();
            
            // Find the contentArea in the parent scene
            StackPane contentArea = (StackPane) backButton.getScene().lookup("#contentArea");
            if (contentArea != null) {
                contentArea.getChildren().clear();
                contentArea.getChildren().add(root);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to navigate to Event List: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle donation button click
     */
    @FXML
    private void onDonateClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/donationadd.fxml"));
            Parent root = loader.load();
            
            // Get the controller and pass the event
            adddonationController controller = loader.getController();
            controller.setEvent(currentEvent);
            
            // Find the contentArea in the parent scene
            StackPane contentArea = (StackPane) donateButton.getScene().lookup("#contentArea");
            if (contentArea != null) {
                contentArea.getChildren().clear();
                contentArea.getChildren().add(root);
            } else {
                showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not find content area");
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to navigate to Donation page: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Show an alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
