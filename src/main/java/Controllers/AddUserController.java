package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import models.User;
import services.UserService;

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

    @FXML private TextField photoField;
    @FXML private Label photoError;

    @FXML
    public void AddUser(ActionEvent event) {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String password = passwordField.getText();
        LocalDate birthDate = birthDateField.getValue();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String photo = photoField.getText().trim();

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

        if (!photo.isEmpty() && !photo.matches(".*\\.(jpg|jpeg|png|gif)$")) {
            photoError.setText("Format d'image invalide (jpg, png...).");
            hasError = true;
        }

        if (hasError) return;

        // Création de l'utilisateur
        User newUser = new User();
        newUser.setNom(firstName);
        newUser.setLastname(lastName);
        newUser.setMdp(password);
        newUser.setNumTel(phone);
        newUser.setAdr(address);
        newUser.setPdp(photo);
        newUser.setId(0);

        UserService userService = new UserService();
        try {
            userService.create(newUser);
            showInfoAlert("Utilisateur ajouté avec succès !");
            clearFormFields();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Échec de l'ajout de l'utilisateur. Veuillez réessayer.");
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
        photoField.clear();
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
        photoField.setStyle("");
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
