package Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import models.User;
import utils.Session;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import javafx.event.ActionEvent;

import java.util.Random;

public class CaptchaController {
    @FXML private Text captchaText;
    @FXML private TextField answerField;
    @FXML private Label errorLabel;

    private String captchaString;
    private Runnable onSuccess;

    public void setOnSuccess(Runnable callback) {
        this.onSuccess = callback;
    }

    @FXML
    public void initialize() {
        generateNewCaptcha();
    }

    private void generateNewCaptcha() {
        // Generate a random 6-character string
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 6; i++) {
            int index = random.nextInt(characters.length());
            sb.append(characters.charAt(index));
        }

        captchaString = sb.toString();
        captchaText.setText("Please type: " + captchaString);
    }

    @FXML
    private void verifyCaptcha(ActionEvent event) {
        String answer = answerField.getText().trim();
        if (answer.equals(captchaString)) {
            if (onSuccess != null) {
                onSuccess.run();
            }
        } else {
            errorLabel.setText("Incorrect text. Please try again.");
            generateNewCaptcha();
            answerField.clear();
        }
    }

    @FXML
    private void handleKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            verifyCaptcha(null);
        }
    }
}