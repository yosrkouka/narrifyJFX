package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import models.User;
import services.UserService;
import utils.Session;
import utils.AuthenticatorUtil;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

public class LoginController {
    @FXML private TextField firstNameField;
    @FXML private PasswordField mdpField;
    @FXML private Button loginButton;
    @FXML private Button signUpButton;

    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        // Add any initialization code here





    }

    @FXML
    private void handleKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleLogin(null);
        }
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = firstNameField.getText();
        String password = mdpField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter both username and password");
            return;
        }

        try {
            User user = userService.findByUsername(username);
            if (user != null && user.getMdp().equals(password)) {
                // Check if user has a valid role
                if (user.getRole() == null || (!user.getRole().equals("admin") && !user.getRole().equals("writer") && !user.getRole().equals("reader"))) {
                    showAlert("Error", "Invalid user role. Please contact administrator.");
                    return;
                }

                // Set the current user in session
                Session.setCurrentUser(user);

                // For admin, bypass security checks and go directly to dashboard
                if (user.getRole().equals("admin")) {
                    loadDashboard(user);
                } else {
                    // For other users, show security checks
                    showCaptchaVerification(() -> {
                        show2FAVerification(() -> {
                            loadDashboard(user);
                        });
                    });
                }
            } else {
                showAlert("Error", "Invalid username or password");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred during login: " + e.getMessage());
        }
    }

    private void loadDashboard(User user) {
        try {
            // Load the appropriate view based on role
            String fxmlFile;
            String title;

            switch (user.getRole()) {
                case "admin":
                    fxmlFile = "/ShowUser.fxml";
                    title = "Admin Dashboard";
                    break;
                case "writer":
                    fxmlFile = "/WriterView.fxml";
                    title = "Writer Dashboard";
                    break;
                case "reader":
                    fxmlFile = "/ReaderView.fxml";
                    title = "Reader Dashboard";
                    break;
                default:
                    showAlert("Error", "Invalid role");
                    return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            // If it's the ShowUser view (admin), set the user
            if (user.getRole().equals("admin")) {
                ShowUserController controller = loader.getController();
                controller.setUser(user);
            }

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();

            // Close the login window
            Stage loginStage = (Stage) loginButton.getScene().getWindow();
            loginStage.close();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load dashboard: " + e.getMessage());
        }
    }

    private void showCaptchaVerification(Runnable onSuccess) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/CaptchaView.fxml"));
            Parent root = loader.load();

            CaptchaController controller = loader.getController();
            controller.setOnSuccess(onSuccess);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Security Verification");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load captcha verification: " + e.getMessage());
        }
    }

    private void show2FAVerification(Runnable onSuccess) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view.fxml"));
            Parent root = loader.load();

            Controller controller = loader.getController();
            controller.setIsSetupMode(false);
            controller.setOnVerificationSuccess(onSuccess);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Two-Factor Authentication");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load 2FA verification: " + e.getMessage());
        }
    }

    @FXML
    private void handleSignUp(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddUser.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Sign Up");
            stage.show();

            // Close the login window
            Stage loginStage = (Stage) signUpButton.getScene().getWindow();
            loginStage.close();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to open sign up window: " + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
