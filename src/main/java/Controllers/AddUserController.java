package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import models.User;
import services.UserService;
import utils.Session;
import utils.AuthenticatorUtil;

import java.io.File;
import java.time.LocalDate;

public class AddUserController {

    @FXML private TextField firstNameField;
    @FXML private Label firstNameError;

    @FXML private TextField lastNameField;
    @FXML private Label lastNameError;

    @FXML private PasswordField passwordField;
    @FXML private Label passwordError;

    @FXML private DatePicker birthDateField;
    @FXML private Label birthDateError;

    @FXML private TextField phoneField;
    @FXML private Label phoneError;

    @FXML private TextField addressField;
    @FXML private Label addressError;

    @FXML private Button choosePhotoButton;
    @FXML private Label photoPathLabel;
    @FXML private Label photoError;

    @FXML private Button logoutButton;

    private File selectedPhotoFile;

    @FXML
    public void initialize() {
        choosePhotoButton.setOnAction(e -> openFileChooser());
    }

    private void openFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une photo de profil");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png", "*.gif")
        );

        Window window = choosePhotoButton.getScene().getWindow();
        File file = fileChooser.showOpenDialog(window);

        if (file != null) {
            selectedPhotoFile = file;
            photoPathLabel.setText(file.getName());
        } else {
            photoPathLabel.setText("Aucun fichier choisi");
        }
    }

    @FXML
    public void AddUser(ActionEvent event) {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String password = passwordField.getText();
        LocalDate birthDate = birthDateField.getValue();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        resetFieldStyles();
        clearErrorLabels();

        boolean hasError = false;

        if (firstName.isEmpty()) {
            firstNameError.setText("Prénom requis.");
            hasError = true;
        } else if (!firstName.matches("[a-zA-Z\\s]+")) {
            firstNameError.setText("Le prénom doit contenir uniquement des lettres.");
            hasError = true;
        }

        if (lastName.isEmpty()) {
            lastNameError.setText("Nom requis.");
            hasError = true;
        } else if (!lastName.matches("[a-zA-Z\\s]+")) {
            lastNameError.setText("Le nom doit contenir uniquement des lettres.");
            hasError = true;
        }

        if (password.isEmpty()) {
            passwordError.setText("Mot de passe requis.");
            hasError = true;
        } else if (password.length() < 6) {
            passwordError.setText("Au moins 6 caractères requis.");
            hasError = true;
        }

        if (birthDate == null) {
            birthDateError.setText("Date de naissance requise.");
            hasError = true;
        }

        if (phone.isEmpty()) {
            phoneError.setText("Numéro requis.");
            hasError = true;
        } else if (!phone.matches("\\d{8,15}")) {
            phoneError.setText("Numéro invalide (8-15 chiffres).");
            hasError = true;
        }

        if (address.isEmpty()) {
            addressError.setText("Adresse requise.");
            hasError = true;
        }

        if (selectedPhotoFile == null) {
            photoError.setText("Veuillez choisir une image.");
            hasError = true;
        } else if (!selectedPhotoFile.getName().matches(".*\\.(jpg|jpeg|png|gif)$")) {
            photoError.setText("Format d'image invalide.");
            hasError = true;
        }

        if (hasError) return;

        // Generate 2FA secret key
        String secretKey = AuthenticatorUtil.generateSecretKey();
        System.out.println("Generated secret key: " + secretKey);

        // Create the user
        User newUser = new User();
        newUser.setNom(firstName);
        newUser.setLastname(lastName);
        newUser.setMdp(password);
        newUser.setNumTel(phone);
        newUser.setAdr(address);
        newUser.setPdp(selectedPhotoFile.getAbsolutePath());
        newUser.setSecretKey(secretKey);

        UserService userService = new UserService();
        try {
            userService.create(newUser);
            System.out.println("User created successfully with secret key: " + newUser.getSecretKey());

            // Set the user in session
            Session.setCurrentUser(newUser);
            System.out.println("User set in session with secret key: " + Session.getCurrentUser().getSecretKey());

            // Show QR code for 2FA setup
            show2FASetup(secretKey, firstName);

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Failed to add user. Please try again.");
        }
    }

    private void show2FASetup(String secretKey, String username) {
        try {
            System.out.println("Loading 2FA setup view...");
            System.out.println("Secret Key: " + secretKey);
            System.out.println("Username: " + username);

            // Load 2FA setup view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view.fxml"));
            Parent root = loader.load();

            // Get the controller and set the secret key
            Controller controller = loader.getController();
            controller.setSecretKey(secretKey);
            controller.setIsSetupMode(true);

            // Create new stage
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Setup Two-Factor Authentication");
            stage.show();

            // Close current window
            Stage currentStage = (Stage) firstNameField.getScene().getWindow();
            currentStage.close();

        } catch (Exception e) {
            System.err.println("Error in show2FASetup: " + e.getMessage());
            e.printStackTrace();
            showErrorAlert("Error setting up 2FA: " + e.getMessage());
        }
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfoAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFormFields() {
        firstNameField.clear();
        lastNameField.clear();
        passwordField.clear();
        birthDateField.setValue(null);
        phoneField.clear();
        addressField.clear();
        photoPathLabel.setText("Aucun fichier choisi");
        selectedPhotoFile = null;
        resetFieldStyles();
        clearErrorLabels();
    }

    private void resetFieldStyles() {
        firstNameField.setStyle("");
        lastNameField.setStyle("");
        passwordField.setStyle("");
        birthDateField.setStyle("");
        phoneField.setStyle("");
        addressField.setStyle("");
        choosePhotoButton.setStyle("");
    }

    private void clearErrorLabels() {
        firstNameError.setText("");
        lastNameError.setText("");
        passwordError.setText("");
        birthDateError.setText("");
        phoneError.setText("");
        addressError.setText("");
        photoError.setText("");
    }
}
