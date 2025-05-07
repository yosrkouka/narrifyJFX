package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import utils.Session;
import models.User;

public class WriterController {
    @FXML private Button logoutButton;
    @FXML private VBox userProfileBox;
    @FXML private ImageView profileImageView;
    @FXML private Text usernameText;
    @FXML private Text roleText;
    @FXML private Text phoneText;
    @FXML private Text addressText;

    @FXML
    public void initialize() {
        // Load and display user profile
        User currentUser = Session.getCurrentUser();
        if (currentUser != null) {
            displayUserProfile(currentUser);
        }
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