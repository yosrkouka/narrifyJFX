package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import models.Enigme;
import services.EnigmeServices;

public class AjoutEnigmeController {

    @FXML private TextField tfDescription;
    @FXML private TextField tfReponseC;
    @FXML private TextField tfDifficulte;
    @FXML private TextField tfPoints;
    @FXML private TextField tfStoryId;

    private EnigmeServices enigmeService = new EnigmeServices();

    @FXML
    void ajouterEnigme(ActionEvent event) throws Exception {
        try {
            String description = tfDescription.getText();
            String reponseC = tfReponseC.getText();
            String difficulte = tfDifficulte.getText();
            int points = Integer.parseInt(tfPoints.getText());
            int storyId = Integer.parseInt(tfStoryId.getText());

            Enigme e1 = new Enigme(0, description, reponseC, difficulte, points, storyId);
            EnigmeServices enigmeService = new EnigmeServices(); // Assure-toi que ce service existe
            enigmeService.ajouter(e1); // Méthode de création à implémenter dans ton service

            showAlert("Succès", "Énigme ajoutée avec succès !");
            clearFields();

        } catch (Exception e) {
            showAlert("Erreur", "Veuillez vérifier les champs. Détails : " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields() {
        tfDescription.clear();
        tfReponseC.clear();
        tfDifficulte.clear();
        tfPoints.clear();
        tfStoryId.clear();
    }
}