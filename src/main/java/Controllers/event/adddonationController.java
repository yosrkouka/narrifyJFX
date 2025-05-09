package Controllers.event;

import models.Donation;
import models.Event;
import services.DonationService;
import services.EventService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.util.StringConverter;
import javafx.util.Duration;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import java.io.IOException;

public class adddonationController implements Initializable {

    private static final String STRIPE_PUBLIC_KEY = "pk_test_51RJkiTP83W7XXTpOyYl3ZewP9VKLHu9nchSCBX05ZZ6i87frx5p3MzT0opJjYE9qA4mQfGcjnLpRBf953mzYmDNi004mGiJcI3";
    private static final String STRIPE_SECRET_KEY = "sk_test_51RJkiTP83W7XXTpObh8npKFu6c1kPBdUnzTe9XGKXTI3OEiQOhH95PrVUZMSGwH9M7NzLxHKFLJsA8lVdiyJ9jTK00vmauauGe";

    @FXML
    private ComboBox<Event> eventComboBox;

    @FXML
    private TextField montantField;

    @FXML
    private TextArea messageField;

    @FXML
    private Label montantError;

    @FXML
    private Label messageError;

    @FXML
    private Label statusMessage;

    @FXML
    private Button submitButton;

    @FXML
    private Button cancelButton;
    
    @FXML
    private VBox contentArea;

    private Event currentEvent;
    private DonationService donationService;
    private EventService eventService;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            // Initialize Stripe with your secret key
            Stripe.apiKey = STRIPE_SECRET_KEY;
            
            donationService = new DonationService();
            eventService = new EventService();

            // Load events into combobox
            loadEvents();

            // Setup event combo box display
            setupEventComboBox();

            // Setup validation
            setupValidation();

            // Initial state for error labels
            montantError.setText("");
            messageError.setText("");
            statusMessage.setText("");

            // Apply text formatter for montant field to only allow numeric input with decimal point
            UnaryOperator<TextFormatter.Change> montantFilter = change -> {
                String newText = change.getControlNewText();
                if (newText.isEmpty()) {
                    return change;
                }

                if (Pattern.matches("^\\d*\\.?\\d*$", newText)) {
                    return change;
                }
                
                return null;
            };
            montantField.setTextFormatter(new TextFormatter<>(montantFilter));

            // Setup form validation bindings
            setupFormBindings();
        } catch (Exception e) {
            e.printStackTrace();
            statusMessage.setText("Erreur d'initialisation: " + e.getMessage());
            statusMessage.setStyle("-fx-text-fill: red;");
        }
    }

    private void setupEventComboBox() {
        eventComboBox.setConverter(new StringConverter<Event>() {
            @Override
            public String toString(Event event) {
                return event == null ? "" : event.getTitre();
            }

            @Override
            public Event fromString(String string) {
                return null; // Not needed for ComboBox
            }
        });
    }

    private void loadEvents() {
        try {
            List<Event> events = eventService.findAll();
            eventComboBox.setItems(FXCollections.observableArrayList(events));
        } catch (SQLException e) {
            statusMessage.setText("Erreur lors du chargement des événements: " + e.getMessage());
            statusMessage.getStyleClass().add("error");
        }
    }

    private void setupValidation() {
        // Real-time validation for montant field
        montantField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateMontant();
        });

        // Real-time validation for message field
        messageField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateMessage();
        });

        // Event ComboBox validation
        eventComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                eventComboBox.getStyleClass().add("error");
            } else {
                eventComboBox.getStyleClass().removeAll("error");
            }
        });
    }

    private boolean validateMontant() {
        String montant = montantField.getText().trim();
        if (montant.isEmpty()) {
            montantError.setText("Le montant est requis");
            return false;
        }
        try {
            double amount = Double.parseDouble(montant);
            if (amount <= 0) {
                montantError.setText("Le montant doit être positif");
                return false;
            }
            montantError.setText("");
            return true;
        } catch (NumberFormatException e) {
            montantError.setText("Montant invalide");
            return false;
        }
    }

    private boolean validateMessage() {
        String message = messageField.getText().trim();
        if (message.length() > 500) {
            messageError.setText("Le message ne doit pas dépasser 500 caractères");
            return false;
        }
        messageError.setText("");
        return true;
    }

    private void setupFormBindings() {
        // Disable submit button when form is not valid
        BooleanBinding formValid = Bindings.createBooleanBinding(
                () -> eventComboBox.getValue() != null &&
                      validateMontant() &&
                      validateMessage(),
                eventComboBox.valueProperty(),
                montantField.textProperty(),
                messageField.textProperty()
        );
        submitButton.disableProperty().bind(formValid.not());
    }

    public void setEvent(Event event) {
        this.currentEvent = event;
        if (event != null) {
            eventComboBox.setValue(event);
            eventComboBox.setDisable(true); // Disable selection since it's predetermined
        }
    }

    @FXML
    private void onSubmit() {
        if (!validateMontant() || !validateMessage()) {
            return;
        }

        try {
            double amount = Double.parseDouble(montantField.getText().trim());
            String message = messageField.getText().trim();

            // Create PaymentIntent with Stripe
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount((long) (amount * 100)) // Convert to cents
                .setCurrency("eur")
                .setDescription("Donation pour " + currentEvent.getTitre())
                .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);

            // Show payment confirmation dialog
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de paiement");
            alert.setHeaderText("Confirmer le paiement");
            alert.setContentText("Montant: " + amount + " EUR\n" +
                               "Cliquez sur OK pour procéder au paiement.");

            if (alert.showAndWait().get() == ButtonType.OK) {
                // Create donation record
                Donation donation = new Donation();
                donation.setMontant(amount);
                donation.setMessage(message);
                donation.setType_don("Monétaire");
                donation.setEvent(currentEvent); // Use setEvent instead of setId_event
                donation.setDate_don(LocalDateTime.now());

                donationService.insert(donation); // Use insert instead of save

                // Show success message
                statusMessage.setText("Donation enregistrée avec succès!");
                statusMessage.setStyle("-fx-text-fill: green;");

                // Navigate back to event details
                navigateToEventList();
            }

        } catch (StripeException e) {
            statusMessage.setText("Erreur de paiement: " + e.getMessage());
            statusMessage.setStyle("-fx-text-fill: red;");
        } catch (SQLException e) {
            statusMessage.setText("Erreur lors de l'enregistrement: " + e.getMessage());
            statusMessage.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void onCancel() {
        navigateToEventList();
    }

    private void navigateToEventList() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/show details.fxml"));
            Parent root = loader.load();
            
            // Find the contentArea in the parent scene
            StackPane contentArea = (StackPane) cancelButton.getScene().lookup("#contentArea");
            if (contentArea != null) {
                contentArea.getChildren().clear();
                contentArea.getChildren().add(root);
                
                // If we have an event, load it in the details view
                if (currentEvent != null) {
                    showdetailsController controller = loader.getController();
                    controller.setEvent(currentEvent);
                }
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to navigate back to event details: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
