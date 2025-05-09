package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import models.Enigme;
import models.Story;
import services.EnigmeServices;
import services.StoryService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class AjoutEnigmeController {

    @FXML
    private TextField descriptionField;

    @FXML
    private TextField reponseCField;

    @FXML
    private ComboBox<Integer> difficulteComboBox;

    @FXML
    private TextField pointsField;

    @FXML
    private ComboBox<Story> storyComboBox;

    @FXML
    private Label errorDescription;

    @FXML
    private Label errorReponse;

    @FXML
    private Label errorDifficulte;

    @FXML
    private Label errorPoints;

    @FXML
    private Label errorStory;

    @FXML
    private Label apiStatusLabel;

    private EnigmeServices enigmeService;
    private StoryService storyService;

    @FXML
    public void initialize() throws SQLException {
        enigmeService = new EnigmeServices();
        storyService = new StoryService();
        
        // Initialiser la liste des difficultés (1 à 5)
        for (int i = 1; i <= 5; i++) {
            difficulteComboBox.getItems().add(i);
        }
        
        // Initialiser la liste des histoires
        List<Story> stories = storyService.getAll();
        storyComboBox.getItems().addAll(stories);
        
        // Configurer l'affichage des histoires dans le ComboBox pour ne montrer que l'ID
        storyComboBox.setCellFactory(param -> new ListCell<Story>() {
            @Override
            protected void updateItem(Story item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("ID: " + item.getId());
                }
            }

            // Récupérer la réponse de l'API
            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) { // Succes
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                // Traiter la réponse JSON ici
                String generatedDescription = parseApiResponse(response.toString()); // Extraire la description de l'énigme depuis la réponse JSON
                descriptionField.setText(generatedDescription);

                // Tu peux également remplir d'autres champs en fonction de la réponse de l'API
                reponseCField.setText("Réponse générée");
                difficulteComboBox.setValue(3); // Exemple de difficulté générée
                pointsField.setText("10");

                apiStatusLabel.setText("Énigme générée avec succès !");
            } else {
                apiStatusLabel.setText("Erreur de l'API : " + responseCode);
            }
        } catch (Exception e) {
            apiStatusLabel.setText("Erreur : " + e.getMessage());
        }
    }

    // Méthode pour parser la réponse JSON
    private String parseApiResponse(String responseBody) {
        // Ici, tu dois parser la réponse JSON pour extraire la description de l'énigme
        // Exemple : {"choices": [{"text": "Voici votre énigme..."}]}
        // Tu peux utiliser une bibliothèque JSON comme Jackson ou Gson pour ça

        // Pour l'instant, on retourne une chaîne fixe, mais à adapter selon la réponse de l'API
        return "Voici une énigme générée automatiquement.";
    }

    @FXML
    void ajouterEnigme(ActionEvent event) {
        clearErrorLabels();

        boolean valid = true;

        String description = descriptionField.getText().trim();
        String reponse = reponseCField.getText().trim();
        String pointsText = pointsField.getText().trim();
        Integer difficulte = difficulteComboBox.getValue();
        Story selectedStory = storyComboBox.getValue();

        if (description.isEmpty()) {
            errorDescription.setText("La description est requise.");
            valid = false;
        }

        if (reponse.isEmpty()) {
            errorReponse.setText("La réponse est requise.");
            valid = false;
        }

        int points = 0;
        try {
            points = Integer.parseInt(pointsText);
            if (points < 0) {
                errorPoints.setText("Les points doivent être positifs.");
                valid = false;
            }
        } catch (NumberFormatException e) {
            errorPoints.setText("Veuillez entrer un nombre valide.");
            valid = false;
        }

        if (difficulte == null) {
            errorDifficulte.setText("Veuillez choisir une difficulté.");
            valid = false;
        }

        if (selectedStory == null) {
            errorStory.setText("Veuillez choisir une histoire.");
            valid = false;
        }

        if (!valid) return;

        try {
            Enigme enigme = new Enigme(
                    0,
                    description,
                    reponse,
                    String.valueOf(difficulte),
                    points,
                    selectedStory.getId()
            );

            enigmeService.create(enigme);
            showAlert("Succès", "Énigme ajoutée avec succès !");
            clearFields();
        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue : " + e.getMessage());
        }
    }

    private void clearFields() {
        descriptionField.clear();
        reponseCField.clear();
        difficulteComboBox.setValue(null);
        pointsField.clear();
        storyComboBox.setValue(null);
        clearErrorLabels();
    }

    private void clearErrorLabels() {
        errorDescription.setText("");
        errorReponse.setText("");
        errorPoints.setText("");
        errorDifficulte.setText("");
        errorStory.setText("");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void retourListeEnigmes(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/AfficherEnigme.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) descriptionField.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible de charger l'affichage des énigmes.");
        }
    }
}