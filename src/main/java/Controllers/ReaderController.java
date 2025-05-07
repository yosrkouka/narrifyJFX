package Controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import utils.ChatBubble;
import utils.GeminiChatService;
import utils.Session;
import models.User;

public class ReaderController {
    @FXML private Button logoutButton;
    @FXML private VBox userProfileBox;
    @FXML private ImageView profileImageView;
    @FXML private Text usernameText;
    @FXML private Text roleText;
    @FXML private Text phoneText;
    @FXML private Text addressText;

    // Chatbot UI components
    @FXML private VBox chatMessagesBox;
    @FXML private TextField messageField;
    @FXML private Button sendButton;
    @FXML private Button clearChatButton;

    // Chat service
    private final GeminiChatService chatService = new GeminiChatService();
    private boolean isFirstInteraction = true;

    @FXML
    public void initialize() {
        // Load and display user profile
        User currentUser = Session.getCurrentUser();
        if (currentUser != null) {
            displayUserProfile(currentUser);
        }

        // Add welcome message from bot
        Platform.runLater(this::displayWelcomeMessage);

        // Set focus to message field
        Platform.runLater(() -> messageField.requestFocus());
    }

    private void displayWelcomeMessage() {
        String welcomeMessage = "Hello! I'm your Narrify Assistant. How can I help you today?";
        ChatBubble botBubble = new ChatBubble(welcomeMessage, ChatBubble.MessageType.BOT);
        chatMessagesBox.getChildren().add(botBubble);
    }

    private void displayUserProfile(User user) {
        // Set profile image
        try {
            if (user.getPdp() != null && !user.getPdp().isEmpty()) {
                Image image = new Image("file:" + user.getPdp());
                profileImageView.setImage(image);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Set user information
        usernameText.setText(user.getNom() + " " + user.getLastname());
        roleText.setText("Role: " + user.getRole());
        phoneText.setText("Phone: " + user.getNumTel());
        addressText.setText("Address: " + user.getAdr());
    }

    @FXML
    private void sendMessage(ActionEvent event) {
        String message = messageField.getText().trim();
        if (message.isEmpty()) {
            return;
        }

        // Add user message bubble
        ChatBubble userBubble = new ChatBubble(message, ChatBubble.MessageType.USER);
        chatMessagesBox.getChildren().add(userBubble);

        // Clear input field
        messageField.clear();

        // Show typing indicator
        Text typingIndicator = new Text("Assistant is typing...");
        typingIndicator.getStyleClass().add("typing-indicator");
        chatMessagesBox.getChildren().add(typingIndicator);

        // Get response from Gemini
        chatService.sendMessage(message)
                .thenAccept(response -> {
                    Platform.runLater(() -> {
                        // Remove typing indicator
                        chatMessagesBox.getChildren().remove(typingIndicator);

                        // Add bot response bubble
                        ChatBubble botBubble = new ChatBubble(response, ChatBubble.MessageType.BOT);
                        chatMessagesBox.getChildren().add(botBubble);

                        // Scroll to bottom
                        botBubble.requestFocus();
                    });
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        // Remove typing indicator
                        chatMessagesBox.getChildren().remove(typingIndicator);

                        // Add error message
                        ChatBubble errorBubble = new ChatBubble(
                                "Sorry, I encountered an error: " + ex.getMessage(),
                                ChatBubble.MessageType.BOT
                        );
                        chatMessagesBox.getChildren().add(errorBubble);
                    });
                    return null;
                });
    }

    @FXML
    private void clearChat(ActionEvent event) {
        chatMessagesBox.getChildren().clear();
        chatService.clearHistory();
        displayWelcomeMessage();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            // Clear the session
            Session.clearSession();

            // Load the login page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();

            // Create new stage for login
            Stage loginStage = new Stage();
            loginStage.setTitle("Login");
            loginStage.setScene(new Scene(root));

            // Close the current stage
            Stage currentStage = (Stage) logoutButton.getScene().getWindow();
            currentStage.close();

            // Show the login stage
            loginStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Error during logout: " + e.getMessage());
        }
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
} 