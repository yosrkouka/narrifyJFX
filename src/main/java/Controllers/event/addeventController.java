package Controllers.event;

import models.Event;
import services.EventService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.regex.Pattern;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class addeventController implements Initializable {

    @FXML
    private TextField titleField;
    @FXML
    private Label titleError;
    
    @FXML
    private ComboBox<String> eventTypeCombo;
    @FXML
    private Label typeError;
    
    @FXML
    private TextArea descriptionArea;
    @FXML
    private Label descriptionError;
    
    @FXML
    private DatePicker datePicker;
    @FXML
    private ComboBox<String> hourCombo;
    @FXML
    private ComboBox<String> minuteCombo;
    @FXML
    private Label dateError;
    
    @FXML
    private TextField locationField;
    @FXML
    private Label locationError;
    
    @FXML
    private Spinner<Integer> participantsSpinner;
    @FXML
    private Label participantsError;
    
    @FXML
    private TextField objectiveField;
    @FXML
    private Label objectiveError;
    
    @FXML
    private Button backButton;
    @FXML
    private Button saveButton;
    
    @FXML
    private Button generateWithAIButton;
    
    private EventService eventService;
    private boolean isFormValid = false;
    
    // Event types list
    private final List<String> eventTypes = List.of(
            "Conference", "Workshop", "Seminar", "Fundraiser", 
            "Social Gathering", "Charity Auction", "Sport Event", 
            "Cultural Event", "Educational", "Other"
    );
    
    private Event eventToEdit;
    private Runnable onEventSavedCallback;
    private boolean isEditMode = false;

    private static final String GEMINI_API_KEY = "AIzaSyDLNAABCsUG25IKaZfmyi4oEH_WiE1nYnY";
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    public void setEventToEdit(Event event) {
        this.eventToEdit = event;
        this.isEditMode = true;
        populateFields();
    }

    public void setOnEventSavedCallback(Runnable callback) {
        this.onEventSavedCallback = callback;
    }

    private void populateFields() {
        if (eventToEdit != null) {
            titleField.setText(eventToEdit.getTitre());
            eventTypeCombo.setValue(eventToEdit.getType_evenement());
            descriptionArea.setText(eventToEdit.getDescription());
            datePicker.setValue(eventToEdit.getDate().toLocalDate());
            hourCombo.setValue(String.format("%02d", eventToEdit.getDate().getHour()));
            minuteCombo.setValue(String.format("%02d", eventToEdit.getDate().getMinute()));
            locationField.setText(eventToEdit.getLieu());
            participantsSpinner.getValueFactory().setValue(eventToEdit.getNbr_participant());
            objectiveField.setText(String.valueOf(eventToEdit.getCollect_objectif()));
        }
    }
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        eventService = new EventService();
        
        // Initialize components
        setupEventTypeComboBox();
        setupTimeComboBoxes();
        setupParticipantsSpinner();
        
        // Apply CSS styles
        setupStylesheet();
        
        // Setup real-time validation
        setupValidation();

        // Setup AI generation button
        setupAIGeneration();
    }
    
    private void setupStylesheet() {
        // Do nothing - CSS is now applied directly in the FXML loader
        // Stylesheet will be loaded by the parent controller that loads this form
    }
    
    private void setupEventTypeComboBox() {
        eventTypeCombo.setItems(FXCollections.observableArrayList(eventTypes));
    }
    
    private void setupTimeComboBoxes() {
        // Setup hours (00-23)
        List<String> hours = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            hours.add(String.format("%02d", i));
        }
        hourCombo.setItems(FXCollections.observableArrayList(hours));
        
        // Setup minutes (00-59)
        List<String> minutes = new ArrayList<>();
        for (int i = 0; i < 60; i++) {
            minutes.add(String.format("%02d", i));
        }
        minuteCombo.setItems(FXCollections.observableArrayList(minutes));
        
        // Default to current time
        LocalTime now = LocalTime.now();
        hourCombo.setValue(String.format("%02d", now.getHour()));
        minuteCombo.setValue(String.format("%02d", now.getMinute()));
        
        // Default date to today
        datePicker.setValue(LocalDate.now());
    }
    
    private void setupParticipantsSpinner() {
        SpinnerValueFactory<Integer> valueFactory = 
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 50);
        participantsSpinner.setValueFactory(valueFactory);
        
        // Ensure only numbers can be entered manually
        participantsSpinner.getEditor().textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                participantsSpinner.getValueFactory().setValue(1);
            } else {
                try {
                    Integer.parseInt(newValue);
                } catch (NumberFormatException e) {
                    participantsSpinner.getEditor().setText(oldValue);
                }
            }
        });
    }
    
    private void setupValidation() {
        // Title validation
        titleField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateTitle();
        });
        
        // Event type validation
        eventTypeCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateEventType();
        });
        
        // Description validation
        descriptionArea.textProperty().addListener((observable, oldValue, newValue) -> {
            validateDescription();
        });
        
        // Date validation - multiple controls
        datePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateDate();
        });
        hourCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateDate();
        });
        minuteCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateDate();
        });
        
        // Location validation
        locationField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateLocation();
        });
        
        // Objective validation
        objectiveField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateObjective();
        });
    }
    
    private boolean validateTitle() {
        String title = titleField.getText().trim();
        
        if (title.isEmpty()) {
            titleError.setText("Title is required");
            return false;
        } else if (title.length() < 3) {
            titleError.setText("Title must be at least 3 characters");
            return false;
        } else if (title.length() > 100) {
            titleError.setText("Title must be less than 100 characters");
            return false;
        } else {
            titleError.setText("");
            return true;
        }
    }
    
    private boolean validateEventType() {
        String eventType = eventTypeCombo.getValue();
        
        if (eventType == null || eventType.trim().isEmpty()) {
            typeError.setText("Event type is required");
            return false;
        } else {
            typeError.setText("");
            return true;
        }
    }
    
    private boolean validateDescription() {
        String description = descriptionArea.getText().trim();
        
        if (description.isEmpty()) {
            descriptionError.setText("Description is required");
            return false;
        } else if (description.length() < 10) {
            descriptionError.setText("Description must be at least 10 characters");
            return false;
        } else {
            descriptionError.setText("");
            return true;
        }
    }
    
    private boolean validateDate() {
        LocalDate date = datePicker.getValue();
        String hour = hourCombo.getValue();
        String minute = minuteCombo.getValue();
        
        if (date == null) {
            dateError.setText("Date is required");
            return false;
        }
        
        if (hour == null || minute == null) {
            dateError.setText("Time is required");
            return false;
        }
        
        LocalDateTime selectedDateTime = LocalDateTime.of(
                date,
                LocalTime.of(Integer.parseInt(hour), Integer.parseInt(minute))
        );
        
        if (selectedDateTime.isBefore(LocalDateTime.now())) {
            dateError.setText("Date and time must be in the future");
            return false;
        } else {
            dateError.setText("");
            return true;
        }
    }
    
    private boolean validateLocation() {
        String location = locationField.getText().trim();
        
        if (location.isEmpty()) {
            locationError.setText("Location is required");
            return false;
        } else if (location.length() < 3) {
            locationError.setText("Location must be at least 3 characters");
            return false;
        } else {
            locationError.setText("");
            return true;
        }
    }
    
    private boolean validateObjective() {
        String objective = objectiveField.getText().trim();
        
        if (objective.isEmpty()) {
            objectiveError.setText("Collection objective is required");
            return false;
        }
        
        try {
            double value = Double.parseDouble(objective);
            if (value <= 0) {
                objectiveError.setText("Objective must be greater than 0");
                return false;
            } else {
                objectiveError.setText("");
                return true;
            }
        } catch (NumberFormatException e) {
            objectiveError.setText("Please enter a valid number");
            return false;
        }
    }
    
    private boolean validateForm() {
        boolean isTitleValid = validateTitle();
        boolean isTypeValid = validateEventType();
        boolean isDescriptionValid = validateDescription();
        boolean isDateValid = validateDate();
        boolean isLocationValid = validateLocation();
        boolean isObjectiveValid = validateObjective();
        
        return isTitleValid && isTypeValid && isDescriptionValid && 
               isDateValid && isLocationValid && isObjectiveValid;
    }
    
    @FXML
    private void onSaveClicked() {
        if (!validateForm()) {
            showAlert(Alert.AlertType.ERROR, "Form Error", "Please fix the errors in the form");
            return;
        }
        
        try {
            // Create or get event object
            Event event = isEditMode ? eventToEdit : new Event();
            
            // Update event properties
            event.setTitre(titleField.getText().trim());
            event.setType_evenement(eventTypeCombo.getValue());
            event.setDescription(descriptionArea.getText().trim());
            
            // Build date time
            LocalDate date = datePicker.getValue();
            int hour = Integer.parseInt(hourCombo.getValue());
            int minute = Integer.parseInt(minuteCombo.getValue());
            LocalDateTime dateTime = LocalDateTime.of(date, LocalTime.of(hour, minute));
            event.setDate(dateTime);
            
            event.setLieu(locationField.getText().trim());
            event.setNbr_participant(participantsSpinner.getValue());
            event.setCollect_objectif(Double.parseDouble(objectiveField.getText().trim()));
            
            // Save to database
            if (isEditMode) {
                eventService.update(event);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Event successfully updated!");
            } else {
                eventService.insert(event);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Event successfully created!");
            }
            
            // Call the callback if it exists
            if (onEventSavedCallback != null) {
                onEventSavedCallback.run();
            }
            
            // Clear form or go back
            if (isEditMode) {
                navigateToEventList();
            } else {
                resetForm();
            }
            
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Error saving event: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void resetForm() {
        titleField.clear();
        eventTypeCombo.setValue(null);
        descriptionArea.clear();
        datePicker.setValue(LocalDate.now());
        hourCombo.setValue(String.format("%02d", LocalTime.now().getHour()));
        minuteCombo.setValue(String.format("%02d", LocalTime.now().getMinute()));
        locationField.clear();
        participantsSpinner.getValueFactory().setValue(50);
        objectiveField.clear();
        
        // Reset validation styles
        titleError.setText("");
        typeError.setText("");
        descriptionError.setText("");
        dateError.setText("");
        locationError.setText("");
        participantsError.setText("");
        objectiveError.setText("");
    }
    
    @FXML
    private void onBackClicked() {
        // Confirm before going back if form has data
        if (!titleField.getText().isEmpty() || !descriptionArea.getText().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Navigation");
            alert.setHeaderText("Are you sure you want to go back to the event list?");
            alert.setContentText("All entered data will be lost.");
            
            if (alert.showAndWait().get() == ButtonType.OK) {
                navigateToEventList();
            }
        } else {
            navigateToEventList();
        }
    }
    
    private void navigateToEventList() {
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
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setupAIGeneration() {
        generateWithAIButton.setOnAction(event -> {
            String description = descriptionArea.getText().trim();
            if (description.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Warning", "Please enter a description first");
                return;
            }

            // Disable the button and show loading state
            generateWithAIButton.setDisable(true);
            String originalText = generateWithAIButton.getText();
            generateWithAIButton.setText("Generating...");

            // Run AI generation in a separate thread
            new Thread(() -> {
                try {
                    generateEventWithAI(description);
                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to generate event: " + e.getMessage());
                    });
                } finally {
                    javafx.application.Platform.runLater(() -> {
                        // Restore button state
                        generateWithAIButton.setDisable(false);
                        generateWithAIButton.setText(originalText);
                    });
                }
            }).start();
        });
    }

    private void generateEventWithAI(String description) throws Exception {
        System.out.println("Starting AI generation with description: " + description);
        
        HttpClient client = HttpClient.newHttpClient();
        
        // Create the request body with improved prompt for realistic collection objectives
        String requestBody = String.format(
            "{\"contents\":[{\"parts\":[{\"text\":\"You are a helpful event planning assistant with expertise in fundraising and event budgeting. Based on this description, generate event details in valid JSON format. " +
            "Include these fields exactly: " +
            "- title (string): A catchy and professional title " +
            "- type (one of: Conference, Workshop, Seminar, Fundraiser, Social Gathering, Charity Auction, Sport Event, Cultural Event, Educational, Other) " +
            "- location (string): A suitable venue " +
            "- participants (integer): A realistic number based on the event type and venue " +
            "- collection_objective (number): Set a realistic fundraising goal in euros based on: " +
            "  * For Charity/Fundraising events: Consider potential donor capacity and event scale (typically 5000€-50000€) " +
            "  * For Cultural/Sport events: Consider ticket prices and attendance (typically 2000€-15000€) " +
            "  * For Educational/Professional events: Consider registration fees and sponsorships (typically 3000€-20000€) " +
            "  * For Social events: Consider minimal costs and small donations (typically 500€-5000€) " +
            "- description (string): A detailed and professional description of the event (at least 100 words) " +
            "\\n\\nDescription to base this on: %s\"}]}]}",
            description
        );

        System.out.println("Sending request to Gemini API...");
        System.out.println("Request URL: " + GEMINI_API_URL);
        System.out.println("Request body: " + requestBody);
        
        // Create the HTTP request
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(GEMINI_API_URL + "?key=" + GEMINI_API_KEY))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

        try {
            // Send the request and get the response
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Received response from Gemini API. Status code: " + response.statusCode());
            System.out.println("Response body: " + response.body());

            if (response.statusCode() != 200) {
                throw new Exception("API request failed with status code: " + response.statusCode() + "\nResponse: " + response.body());
            }

            // Parse the response
            JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();
            String generatedText = jsonResponse
                .getAsJsonArray("candidates")
                .get(0)
                .getAsJsonObject()
                .getAsJsonObject("content")
                .getAsJsonArray("parts")
                .get(0)
                .getAsJsonObject()
                .get("text")
                .getAsString();

            System.out.println("Generated text: " + generatedText);

            // Update the form with the generated content
            updateFormWithAIResponse(generatedText);
        } catch (Exception e) {
            System.err.println("Error during AI generation: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void updateFormWithAIResponse(String jsonResponse) {
        try {
            System.out.println("Raw response to parse: " + jsonResponse);
            
            // First try to clean the response if it contains markdown backticks
            if (jsonResponse.contains("```json")) {
                jsonResponse = jsonResponse.substring(jsonResponse.indexOf("```json") + 7);
                if (jsonResponse.contains("```")) {
                    jsonResponse = jsonResponse.substring(0, jsonResponse.indexOf("```"));
                }
            } else if (jsonResponse.contains("```")) {
                jsonResponse = jsonResponse.substring(jsonResponse.indexOf("```") + 3);
                if (jsonResponse.contains("```")) {
                    jsonResponse = jsonResponse.substring(0, jsonResponse.indexOf("```"));
                }
            }
            
            // Remove any leading/trailing whitespace
            jsonResponse = jsonResponse.trim();
            
            System.out.println("Cleaned JSON to parse: " + jsonResponse);
            
            JsonObject json = JsonParser.parseString(jsonResponse).getAsJsonObject();
            
            javafx.application.Platform.runLater(() -> {
                try {
                    if (json.has("title")) {
                        String title = json.get("title").getAsString();
                        System.out.println("Setting title: " + title);
                        titleField.setText(title);
                    }
                    
                    if (json.has("type")) {
                        String type = json.get("type").getAsString();
                        System.out.println("Setting type: " + type);
                        eventTypeCombo.setValue(type);
                    }
                    
                    if (json.has("description")) {
                        String detailedDescription = json.get("description").getAsString();
                        System.out.println("Setting description: " + detailedDescription);
                        descriptionArea.setText(detailedDescription);
                    }
                    
                    if (json.has("location")) {
                        String location = json.get("location").getAsString();
                        System.out.println("Setting location: " + location);
                        locationField.setText(location);
                    }
                    
                    if (json.has("participants")) {
                        try {
                            int participants = json.get("participants").getAsInt();
                            System.out.println("Setting participants: " + participants);
                            participantsSpinner.getValueFactory().setValue(participants);
                        } catch (Exception e) {
                            System.err.println("Error setting participants: " + e.getMessage());
                        }
                    }
                    
                    if (json.has("objective") || json.has("collection_objective")) {
                        String objective;
                        if (json.has("collection_objective")) {
                            objective = json.get("collection_objective").getAsString();
                        } else {
                            objective = json.get("objective").getAsString();
                        }
                        System.out.println("Setting objective: " + objective);
                        objectiveField.setText(objective);
                    }
                } catch (Exception e) {
                    System.err.println("Error updating form fields: " + e.getMessage());
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to update form fields: " + e.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Error parsing JSON response: " + e.getMessage());
            System.err.println("Raw response was: " + jsonResponse);
            e.printStackTrace();
            javafx.application.Platform.runLater(() -> {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to parse AI response: " + e.getMessage());
            });
        }
    }
}
