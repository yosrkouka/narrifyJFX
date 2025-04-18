package Controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import models.User;
import services.UserService;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ShowUserController implements Initializable {

    @FXML
    private VBox userListVBox;

    @FXML
    private Button deleteButton;

    @FXML
    private Button updateUserButton;

    @FXML
    private TextField updateNomField;

    @FXML
    private TextField updateLastnameField;

    @FXML
    private PasswordField updateMdpField;

    @FXML
    private TextField updateNumTelField;

    @FXML
    private TextField updateAdrField;

    @FXML
    private TextField updatePdpField;

    private final UserService userService = new UserService();
    private User selectedUser = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadUsers();
    }

    private void loadUsers() {
        userListVBox.getChildren().clear();
        try {
            List<User> users = userService.getAll();

            for (User user : users) {
                HBox userCard = createUserCard(user);
                userListVBox.getChildren().add(userCard);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private HBox createUserCard(User user) {
        HBox card = new HBox(15);
        card.setStyle("-fx-padding: 10; -fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");

        Label idLabel = new Label("ID: " + user.getId());
        Label nomLabel = new Label("Nom: " + user.getNom());
        Label lastnameLabel = new Label("Lastname: " + user.getLastname());
        Label telLabel = new Label("Tel: " + user.getNumTel());
        Label adrLabel = new Label("Adr: " + user.getAdr());

        Button selectButton = new Button("Select");
        selectButton.setOnAction(e -> populateFields(user));

        card.getChildren().addAll(idLabel, nomLabel, lastnameLabel, telLabel, adrLabel, selectButton);
        return card;
    }

    private void populateFields(User user) {
        this.selectedUser = user;
        updateNomField.setText(user.getNom());
        updateLastnameField.setText(user.getLastname());
        updateMdpField.setText(user.getMdp());
        updateNumTelField.setText(user.getNumTel());
        updateAdrField.setText(user.getAdr());
        updatePdpField.setText(user.getPdp());
    }

    @FXML
    private void deleteUser() {
        if (selectedUser != null) {
            try {
                userService.delete(selectedUser);
                loadUsers();
                clearFields();
                showInfoAlert("User deleted successfully.");
            } catch (Exception e) {
                e.printStackTrace();
                showErrorAlert("Failed to delete user.");
            }
        } else {
            showErrorAlert("Please select a user to delete.");
        }
    }

    @FXML
    private void updateUser() {
        if (selectedUser != null) {
            try {
                selectedUser.setNom(updateNomField.getText());
                selectedUser.setLastname(updateLastnameField.getText());
                selectedUser.setMdp(updateMdpField.getText());
                selectedUser.setNumTel(updateNumTelField.getText());
                selectedUser.setAdr(updateAdrField.getText());
                selectedUser.setPdp(updatePdpField.getText());

                boolean isUpdated = userService.update(selectedUser);
                if (isUpdated) {
                    loadUsers();
                    showInfoAlert("User updated successfully.");
                } else {
                    showErrorAlert("Failed to update user.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                showErrorAlert("An error occurred while updating the user.");
            }
        } else {
            showErrorAlert("Please select a user to update.");
        }
    }

    private void clearFields() {
        updateNomField.clear();
        updateLastnameField.clear();
        updateMdpField.clear();
        updateNumTelField.clear();
        updateAdrField.clear();
        updatePdpField.clear();
        selectedUser = null;
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfoAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


}
