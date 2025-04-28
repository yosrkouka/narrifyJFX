package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import models.User;
import services.UserService;
import utils.Session;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.scene.input.KeyCode;

public class ShowUserController implements Initializable {
    @FXML private Button choosePhotoButton;
    @FXML private Label photoPathLabel;
    @FXML private Label photoError;
    @FXML private TextField searchField;
    @FXML private VBox loggedInUserBox; // VBox to display logged-in user profile

    private File selectedPhotoFile;
    @FXML private VBox userListVBox;

    @FXML private TextField updateNomField;
    @FXML private TextField updateLastnameField;
    @FXML private PasswordField updateMdpField;
    @FXML private TextField updateNumTelField;
    @FXML private TextField updateAdrField;

    @FXML private Button updateUserButton;
    @FXML private Button deleteButton;

    @FXML private Button viewProfileButton;
    @FXML private Button logoutButton;

    private final UserService userService = new UserService();
    private User selectedUser = null;
    private List<User> allUsers;
    private User currentUser = null;

    public void setUser(User user) {
        this.currentUser = user;
        showLoggedInUserProfile(user);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadUsers();
        setupLoggedInUserProfile();
        setupPhotoButton();
        setupSearchField();
        setupViewProfileButton();
        setupEnterKeyHandlers();
    }

    private void setupLoggedInUserProfile() {
        User loggedUser = Session.getCurrentUser();
        if (loggedUser != null) {
            showLoggedInUserProfile(loggedUser);
        }
    }

    private void setupPhotoButton() {
        if (choosePhotoButton != null) {
            choosePhotoButton.setOnAction(e -> openFileChooser());
        }
    }

    private void setupSearchField() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterUsers(newValue);
        });
    }

    private void setupViewProfileButton() {
        viewProfileButton.setOnAction(e -> viewMyProfile());
    }

    private void setupEnterKeyHandlers() {
        updateNomField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                updateUser(null);
            }
        });

        updateLastnameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                updateUser(null);
            }
        });

        updateMdpField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                updateUser(null);
            }
        });

        updateNumTelField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                updateUser(null);
            }
        });

        updateAdrField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                updateUser(null);
            }
        });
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

    private void loadUsers() {
        userListVBox.getChildren().clear();
        try {
            allUsers = userService.getAll();
            for (User user : allUsers) {
                HBox userCard = createUserCard(user);
                userListVBox.getChildren().add(userCard);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void filterUsers(String keyword) {
        userListVBox.getChildren().clear();
        List<User> filtered = allUsers.stream()
                .filter(user -> user.getNom().toLowerCase().contains(keyword.toLowerCase()) ||
                        user.getLastname().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());

        for (User user : filtered) {
            HBox card = createUserCard(user);
            userListVBox.getChildren().add(card);
        }
    }

    private HBox createUserCard(User user) {
        HBox card = new HBox(15);
        card.setStyle("-fx-padding: 10; -fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");

        ImageView profileImageView = new ImageView();
        try {
            if (user.getPdp() != null && !user.getPdp().isEmpty()) {
                File imageFile = new File(user.getPdp());
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    profileImageView.setImage(image);
                    profileImageView.setFitHeight(50);
                    profileImageView.setFitWidth(50);
                    profileImageView.setPreserveRatio(true);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Label nomLabel = new Label("Nom: " + user.getNom());
        Label lastnameLabel = new Label("Lastname: " + user.getLastname());
        Label telLabel = new Label("Tel: " + user.getNumTel());
        Label adrLabel = new Label("Adr: " + user.getAdr());

        Button selectButton = new Button("Select");
        selectButton.setOnAction(e -> selectUser(user));

        Button detailsButton = new Button("Details");
        detailsButton.setOnAction(e -> openFullScreenView(user));

        card.getChildren().addAll(profileImageView, nomLabel, lastnameLabel, telLabel, adrLabel, selectButton, detailsButton);
        return card;
    }

    void selectUser(User user) {
        selectedUser = user;
        updateNomField.setText(user.getNom());
        updateLastnameField.setText(user.getLastname());
        updateNumTelField.setText(user.getNumTel());
        updateAdrField.setText(user.getAdr());

        updateUserButton.setVisible(true);
        deleteButton.setVisible(true);
    }

    private void openFullScreenView(User user) {
        Stage fullScreenStage = new Stage();
        fullScreenStage.setTitle("User Details");

        VBox fullScreenVBox = new VBox(15);
        fullScreenVBox.setStyle("-fx-padding: 20; -fx-background-color: #f9f9f9;");

        Label fullNameLabel = new Label("Full Name: " + user.getNom() + " " + user.getLastname());
        Label phoneLabel = new Label("Phone: " + user.getNumTel());
        Label addressLabel = new Label("Address: " + user.getAdr());
        Label profilePicLabel = new Label("Profile Picture:");

        ImageView fullScreenImageView = new ImageView();
        try {
            if (user.getPdp() != null && !user.getPdp().isEmpty()) {
                File imageFile = new File(user.getPdp());
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    fullScreenImageView.setImage(image);
                    fullScreenImageView.setFitHeight(200);
                    fullScreenImageView.setFitWidth(200);
                    fullScreenImageView.setPreserveRatio(true);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Button updateButton = new Button("Update User");
        updateButton.setStyle("-fx-background-color: #b4465c; -fx-text-fill: white; -fx-font-size: 14px; -fx-border-radius: 5px;");
        updateButton.setOnAction(e -> {
            updateNomField.setText(user.getNom());
            updateLastnameField.setText(user.getLastname());
            updateNumTelField.setText(user.getNumTel());
            updateAdrField.setText(user.getAdr());
            selectedUser = user;
        });

        Button deleteButton = new Button("Delete User");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-border-radius: 5px;");
        deleteButton.setOnAction(e -> deleteUser());

        fullScreenVBox.getChildren().addAll(fullNameLabel, phoneLabel, addressLabel, profilePicLabel, fullScreenImageView, updateButton, deleteButton);

        Scene scene = new Scene(fullScreenVBox, 600, 500);
        fullScreenStage.setScene(scene);
        fullScreenStage.show();
    }

    @FXML
    private void deleteUser() {
        if (selectedUser != null) {
            try {
                userService.delete(selectedUser);
                loadUsers();
                clearFields();
                showInfoAlert("Utilisateur supprimé avec succès.");
            } catch (Exception e) {
                e.printStackTrace();
                showErrorAlert("Échec de la suppression de l'utilisateur.");
            }
        } else {
            showErrorAlert("Aucun utilisateur sélectionné.");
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
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields() {
        updateNomField.clear();
        updateLastnameField.clear();
        updateNumTelField.clear();
        updateAdrField.clear();
        photoPathLabel.setText("Aucun fichier choisi");
        selectedPhotoFile = null;
    }

    @FXML
    public void updateUser(ActionEvent actionEvent) {
        if (selectedUser != null) {
            String nom = updateNomField.getText();
            String lastname = updateLastnameField.getText();
            String tel = updateNumTelField.getText();
            String adr = updateAdrField.getText();

            if (nom.isEmpty() || lastname.isEmpty() || tel.isEmpty() || adr.isEmpty()) {
                showErrorAlert("Tous les champs doivent être remplis.");
                return;
            }

            selectedUser.setNom(nom);
            selectedUser.setLastname(lastname);
            selectedUser.setNumTel(tel);
            selectedUser.setAdr(adr);

            if (selectedPhotoFile != null) {
                selectedUser.setPdp(selectedPhotoFile.getAbsolutePath());
            }

            try {
                userService.update(selectedUser);
                showInfoAlert("Utilisateur mis à jour avec succès.");
                loadUsers();
                clearFields();
                selectedUser = null;
            } catch (Exception e) {
                e.printStackTrace();
                showErrorAlert("Échec de la mise à jour de l'utilisateur.");
            }
        } else {
            showErrorAlert("Aucun utilisateur sélectionné.");
        }
    }

    private void showLoggedInUserProfile(User user) {
        if (user == null || loggedInUserBox == null) return;

        loggedInUserBox.getChildren().clear();

        ImageView profileImage = new ImageView();
        if (user.getPdp() != null && !user.getPdp().isEmpty()) {
            File file = new File(user.getPdp());
            if (file.exists()) {
                Image img = new Image(file.toURI().toString());
                profileImage.setImage(img);
                profileImage.setFitHeight(100);
                profileImage.setFitWidth(100);
                profileImage.setPreserveRatio(true);
            }
        }

        Label fullName = new Label("Nom Complet : " + user.getNom() + " " + user.getLastname());
        Label tel = new Label("Téléphone : " + user.getNumTel());
        Label adr = new Label("Adresse : " + user.getAdr());

        fullName.setStyle("-fx-font-size: 14px; -fx-text-fill: #333333;");
        tel.setStyle("-fx-font-size: 14px; -fx-text-fill: #333333;");
        adr.setStyle("-fx-font-size: 14px; -fx-text-fill: #333333;");

        loggedInUserBox.getChildren().addAll(profileImage, fullName, tel, adr);
    }

    @FXML
    private void viewMyProfile() {
        User loggedUser = Session.getCurrentUser();
        if (loggedUser != null) {
            openFullScreenView(loggedUser);
        } else {
            showErrorAlert("Aucun utilisateur connecté.");
        }
    }

    @FXML
    private void logout() {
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
}
