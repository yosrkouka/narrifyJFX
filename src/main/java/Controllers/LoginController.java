package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import models.User;
import services.UserService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import utils.MyDb;
import utils.Session; // Make sure to import the session utility
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.sql.SQLException;
import javafx.scene.control.Alert.AlertType;
import java.io.IOException;

public class LoginController {

    @FXML private TextField firstNameField; // Used as "username"
    @FXML private TextField mdpField;       // Used as "password"
    @FXML private Label loginMessage;
    @FXML private Button loginButton;
    @FXML private Button signUpButton;
    @FXML private Button forgotPasswordButton;

    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        loginButton.setOnAction(event -> loginUser());
        signUpButton.setOnAction(event -> goToSignUp());
    }

    @FXML
    private void goToSignUp() {
        try {
            // Load AddUser.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddUser.fxml"));
            Parent root = loader.load();

            // Show new stage
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Sign Up");
            stage.show();

            // Close login window
            Stage loginStage = (Stage) signUpButton.getScene().getWindow();
            loginStage.close();

        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Error", "Error loading signup page: " + e.getMessage());
        }
    }



    @FXML
    public void loginUser() {
        String nom = firstNameField.getText().trim();
        String mdp = mdpField.getText().trim();

        if (nom.isEmpty() || mdp.isEmpty()) {
            showAlert(AlertType.WARNING, "Missing Fields", "Please fill in all fields.");
            return;
        }

        try {
            Connection conn = MyDb.getInstance().getConnection();
            String query = "SELECT * FROM user WHERE nom = ? AND mdp = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, nom);
            stmt.setString(2, mdp);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setNom(rs.getString("nom"));
                user.setLastname(rs.getString("lastname"));
                user.setMdp(rs.getString("mdp"));
                user.setNumTel(rs.getString("num_tel"));
                user.setAdr(rs.getString("adr"));
                user.setPdp(rs.getString("pdp"));
                user.setSecretKey(rs.getString("secret_key"));

                System.out.println("Loaded user with secret key: " + user.getSecretKey());

                // Set user in session
                Session.setCurrentUser(user);

                // Show CAPTCHA first
                showCaptchaVerification(user);

            } else {
                showAlert(AlertType.ERROR, "Login Failed", "Incorrect username or password.");
            }

        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "Error connecting to database: " + e.getMessage());
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Error", "Error loading interface: " + e.getMessage());
        }
    }

    private void showCaptchaVerification(User user) {
        try {
            // Load CAPTCHA view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/CaptchaView.fxml"));
            Parent root = loader.load();

            // Get the controller and set the success callback
            CaptchaController captchaController = loader.getController();
            captchaController.setOnSuccess(() -> {
                try {
                    // After CAPTCHA success, show 2FA
                    showTwoFactorAuth(user);
                } catch (Exception e) {
                    showAlert(AlertType.ERROR, "Error", "Error loading 2FA: " + e.getMessage());
                }
            });

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Security Verification");
            stage.show();

            // Close login window
            Stage loginStage = (Stage) loginButton.getScene().getWindow();
            loginStage.close();

        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Error", "Error loading CAPTCHA: " + e.getMessage());
        }
    }

    private void showTwoFactorAuth(User user) throws Exception {
        // Load 2FA view
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view.fxml"));
        Parent root = loader.load();

        // Get the controller and set it to verification mode
        Controller controller = loader.getController();
        controller.setSecretKey(user.getSecretKey());
        controller.setIsSetupMode(false);
        controller.setOnVerificationSuccess(() -> {
            try {
                // Load ShowUser view after successful verification
                FXMLLoader showUserLoader = new FXMLLoader(getClass().getResource("/ShowUser.fxml"));
                Parent showUserRoot = showUserLoader.load();

                // Get the ShowUser controller and set the user
                ShowUserController showUserController = showUserLoader.getController();
                showUserController.setUser(user);

                Stage stage = new Stage();
                stage.setScene(new Scene(showUserRoot));
                stage.setTitle("User Profile");
                stage.show();

                // Close 2FA window
                Stage twoFAStage = (Stage) root.getScene().getWindow();
                twoFAStage.close();
            } catch (Exception e) {
                showAlert(AlertType.ERROR, "Error", "Error loading user profile: " + e.getMessage());
            }
        });

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Two-Factor Authentication");
        stage.show();
    }

    private void showAlert(AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
