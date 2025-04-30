package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import utils.Session;
import utils.AuthenticatorUtil;
import models.User;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;

import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;

import java.io.File;
import java.io.IOException;

public class Controller {
    @FXML
    private ImageView qrImageView;
    @FXML
    private TextField codeField;
    @FXML
    private Label statusLabel;

    private String secretKey;
    private boolean isSetupMode = false;
    private Runnable onVerificationSuccess;

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
        System.out.println("Secret key set in Controller: " + secretKey);
        generateQRCode();
    }

    public void setIsSetupMode(boolean isSetupMode) {
        this.isSetupMode = isSetupMode;
        System.out.println("Set mode to: " + (isSetupMode ? "Setup" : "Verification"));
        qrImageView.setVisible(isSetupMode);
    }

    public void setOnVerificationSuccess(Runnable callback) {
        this.onVerificationSuccess = callback;
    }

    @FXML
    public void initialize() {
        System.out.println("Controller initialized. Current mode: " + (isSetupMode ? "Setup" : "Verification"));
        System.out.println("Current secret key: " + secretKey);

        // If we're in setup mode, we already have the secret key
        if (isSetupMode) {
            System.out.println("In setup mode, generating QR code");
            generateQRCode();
            qrImageView.setVisible(true); // Show QR code only in setup mode
        } else {
            qrImageView.setVisible(false); // Hide QR code in verification mode
            // If we're in verification mode, get the secret key from the session
            User currentUser = Session.getCurrentUser();
            if (currentUser != null) {
                secretKey = currentUser.getSecretKey();
                System.out.println("Loaded secret key from session: " + secretKey);
                if (secretKey == null) {
                    statusLabel.setText("Error: No 2FA setup found");
                    return;
                }
            } else {
                System.out.println("No current user in session");
                statusLabel.setText("Error: No user found");
            }
        }
    }

    private void generateQRCode() {
        try {
            if (secretKey != null) {
                System.out.println("Generating QR code for secret key: " + secretKey);
                // Use the current user's name for the account
                User currentUser = Session.getCurrentUser();
                String username = currentUser != null ? currentUser.getNom() : "user";

                // Generate the QR code URL using Google Authenticator's format
                String otpAuthURL = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s",
                        "Narrify", username, secretKey, "Narrify");
                System.out.println("OTP Auth URL: " + otpAuthURL);

                String qrCodePath = "qrcode.png";
                QRGenerator.generateQRCode(otpAuthURL, qrCodePath);

                File qrCodeFile = new File(qrCodePath);
                if (qrCodeFile.exists()) {
                    System.out.println("QR code file created at: " + qrCodeFile.getAbsolutePath());
                    qrImageView.setImage(new Image(qrCodeFile.toURI().toString()));
                    qrImageView.setVisible(true); // Ensure QR code is visible after setting the image
                } else {
                    System.err.println("QR code file not found at: " + qrCodeFile.getAbsolutePath());
                    statusLabel.setText("Error: QR code file not found");
                }
            } else {
                System.err.println("Secret key is null");
                statusLabel.setText("Error: No secret key provided");
            }
        } catch (Exception e) {
            System.err.println("Error generating QR code: " + e.getMessage());
            e.printStackTrace();
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void verifyCode() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Code", "Please enter the verification code.");
            return;
        }

        try {
            int codeInt = Integer.parseInt(code);
            if (AuthenticatorUtil.verifyCode(codeInt)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Verification successful!");

                if (onVerificationSuccess != null) {
                    onVerificationSuccess.run();
                } else if (isSetupMode) {
                    // After successful setup, go to ShowUser view
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ShowUser.fxml"));
                        Parent root = loader.load();

                        // Get the ShowUser controller and set the user
                        ShowUserController showUserController = loader.getController();
                        showUserController.setUser(Session.getCurrentUser());

                        Stage stage = new Stage();
                        stage.setScene(new Scene(root));
                        stage.setTitle("User Profile");
                        stage.show();

                        // Close 2FA window
                        Stage currentStage = (Stage) codeField.getScene().getWindow();
                        currentStage.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                        showAlert(Alert.AlertType.ERROR, "Error", "Error loading user profile: " + e.getMessage());
                    }
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Invalid verification code.");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a valid 6-digit code.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
