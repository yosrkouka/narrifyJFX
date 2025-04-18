package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import models.User;
import services.UserService;
import java.sql.Connection;
import utils.MyDb;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField firstNameField; // utilisé comme "username"
    @FXML private TextField mdpField;  // utilisé comme "password"
    @FXML private Label loginMessage;
    @FXML private Button loginButton;

    private final UserService userService = new UserService();


    @FXML
    private void initialize() {
        // Handle button click event
        loginButton.setOnAction(event -> loginUser());
    }

    @FXML
    public void loginUser(){
        String nom = firstNameField.getText();
        String mdp = mdpField.getText();

        // Simple validation logic
        if (nom.isEmpty() || mdp.isEmpty()) {
            System.out.println("Please fill out both fields.");
        } else {
            try {
                Connection conn = MyDb.getInstance().getConnection();
                String query = "SELECT * FROM user WHERE nom = ? AND mdp = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, nom);
                stmt.setString(2, mdp);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    System.out.println("✅ Login successful!");

                    // Load the menu.fxml window
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/ShowUser.fxml"));
                    Parent root = loader.load();
                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Menu");
                    stage.show();

                    // Close the login window
                    // login.getScene().getWindow().hide();

                } else {
                    System.out.println("❌ Incorrect email or password.");
                }

            } catch (SQLException e) {
                System.err.println("❌ Database error: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("❌ UI loading error: " + e.getMessage());
            }
        }
    }

   /* public void LoginUser() {
        String username = firstNameField.getText().trim();
        String password = mdpField.getText().trim();

        // Réinitialiser le message
        loginMessage.setText("");
        loginMessage.setTextFill(javafx.scene.paint.Color.RED);

        if (username.isEmpty() || password.isEmpty()) {
            loginMessage.setText("Veuillez remplir tous les champs !");
            return;
        }

        // Rechercher l'utilisateur (exemple)
        User user = userService.findByUsername(username);

        if (user == null) {
            loginMessage.setText("Utilisateur introuvable.");
        } else if (!user.getMdp().equals(password)) {
            loginMessage.setText("Mot de passe incorrect.");
        } else {
            loginMessage.setText("Connexion réussie !");
            loginMessage.setTextFill(javafx.scene.paint.Color.GREEN);

            // TODO : Redirection vers une autre scène
            // ex: SceneManager.load("Dashboard.fxml");
        }
        String nom = firstNameField.getText();
        String mdp = mdpField.getText();

        // Simple validation logic
        if (nom.isEmpty() || mdp.isEmpty()) {
            System.out.println("Please fill out both fields.");
        } else {
            try {
                Connection conn = MyDb.getInstance().getConnection();
                String query = "SELECT * FROM user WHERE nom = ? AND mdp = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, nom);
                stmt.setString(2, mdp);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    System.out.println("✅ Login successful!");

                    // Load the menu.fxml window
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/ShowUser.fxml"));
                    Parent root = loader.load();
                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Menu");
                    stage.show();

                    // Close the login window
                    login.getScene().getWindow().hide();

                } else {
                    System.out.println("❌ Incorrect email or password.");
                }

            } catch (SQLException e) {
                System.err.println("❌ Database error: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("❌ UI loading error: " + e.getMessage());
            }
        }
    }
        */


}
