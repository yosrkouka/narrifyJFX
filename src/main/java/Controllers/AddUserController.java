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
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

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

    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label roleError;

    @FXML private Button logoutButton;

    private File selectedPhotoFile;

    @FXML
    public void initialize() {
        choosePhotoButton.setOnAction(e -> openFileChooser());

        // Initialize role combo box
        roleComboBox.getItems().addAll("writer", "reader");
        roleComboBox.setValue("reader"); // Default value
    }

    @FXML
    private void openFileChooser() {
        try {
            // Load the webcam view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/WebcamView.fxml"));
            Parent root = loader.load();

            WebcamController controller = loader.getController();
            controller.setOnCaptureComplete(() -> {
                String imagePath = controller.getCapturedImagePath();
                if (imagePath != null) {
                    selectedPhotoFile = new File(imagePath);
                    photoPathLabel.setText("Photo captured");
                }
            });

            Stage stage = new Stage();
            stage.setTitle("Take Profile Picture");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Failed to open webcam: " + e.getMessage());
        }
    }

    @FXML
    private void handleKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            AddUser(null);
        }
    }

    @FXML
    private void AddUser(ActionEvent event) {
        // Validate all fields
        if (!validateFields()) {
            return;
        }

        try {
            // Generate 2FA secret key
            String secretKey = AuthenticatorUtil.generateSecretKey();
            System.out.println("Generated secret key: " + secretKey);

            // Create new user
            User newUser = new User();
            newUser.setNom(firstNameField.getText());
            newUser.setLastname(lastNameField.getText());
            newUser.setMdp(passwordField.getText());
            newUser.setNumTel(phoneField.getText());
            newUser.setAdr(addressField.getText());
            newUser.setRole(roleComboBox.getValue());
            newUser.setSecretKey(secretKey);

            // Handle profile photo
            if (selectedPhotoFile != null) {
                newUser.setPdp(selectedPhotoFile.getAbsolutePath());
            }

            // Save user to database
            UserService userService = new UserService();
            userService.create(newUser);

            // Set the current user in session
            Session.setCurrentUser(newUser);

            // Show QR code for 2FA setup
            show2FASetup(secretKey, newUser.getNom());

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Failed to create user: " + e.getMessage());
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
            controller.setOnVerificationSuccess(() -> {
                // After 2FA setup is complete, redirect to appropriate view
                try {
                    String fxmlFile;
                    String title;

                    switch (Session.getCurrentUser().getRole()) {
                        case "writer":
                            fxmlFile = "/WriterView.fxml";
                            title = "Writer Dashboard";
                            break;
                        case "reader":
                            fxmlFile = "/ReaderView.fxml";
                            title = "Reader Dashboard";
                            break;
                        default:
                            showErrorAlert("Invalid role");
                            return;
                    }

                    // Load the appropriate view
                    FXMLLoader viewLoader = new FXMLLoader(getClass().getResource(fxmlFile));
                    Parent viewRoot = viewLoader.load();

                    Stage stage = new Stage();
                    stage.setScene(new Scene(viewRoot));
                    stage.setTitle(title);
                    stage.show();

                    // Close the 2FA setup window
                    Stage currentStage = (Stage) firstNameField.getScene().getWindow();
                    currentStage.close();
                } catch (Exception e) {
                    e.printStackTrace();
                    showErrorAlert("Failed to load dashboard: " + e.getMessage());
                }
            });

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

    private boolean validateFields() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String password = passwordField.getText();
        LocalDate birthDate = birthDateField.getValue();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String role = roleComboBox.getValue();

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
            photoError.setText("Veuillez prendre une photo.");
            hasError = true;
        } else if (!selectedPhotoFile.getName().matches(".*\\.(jpg|jpeg|png|gif)$")) {
            photoError.setText("Format d'image invalide.");
            hasError = true;
        }

        if (role == null || role.isEmpty()) {
            roleError.setText("Veuillez sélectionner un rôle.");
            hasError = true;
        }

        if (hasError) return false;

        return true;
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
        roleComboBox.setValue("reader");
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
        roleComboBox.setStyle("");
    }

    private void clearErrorLabels() {
        firstNameError.setText("");
        lastNameError.setText("");
        passwordError.setText("");
        birthDateError.setText("");
        phoneError.setText("");
        addressError.setText("");
        photoError.setText("");
        roleError.setText("");
    }
}
