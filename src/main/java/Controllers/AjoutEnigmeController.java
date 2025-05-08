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
        });
        
        storyComboBox.setButtonCell(new ListCell<Story>() {
            @Override
            protected void updateItem(Story item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("ID: " + item.getId());
                }
            }
        });
    }

    @FXML
    void ajouterEnigme(ActionEvent event) {
        if (descriptionField.getText().isEmpty() || reponseCField.getText().isEmpty() ||
            difficulteComboBox.getValue() == null || pointsField.getText().isEmpty() ||
            storyComboBox.getValue() == null) {
            showAlert("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        try {
            int points = Integer.parseInt(pointsField.getText());
            int difficulte = difficulteComboBox.getValue();
            
            // Vérifier que la difficulté est entre 1 et 5
            if (difficulte < 1 || difficulte > 5) {
                showAlert("Erreur", "La difficulté doit être comprise entre 1 et 5");
                return;
            }

            Enigme enigme = new Enigme(
                    0,
                descriptionField.getText(),
                reponseCField.getText(),
                String.valueOf(difficulte),
                points,
                storyComboBox.getValue().getEnigme().getStory().getId()
            );

            enigmeService.create(enigme);
            showAlert("Succès", "Énigme ajoutée avec succès");
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Les points doivent être un nombre valide");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields() {
        descriptionField.clear();
        reponseCField.clear();
        difficulteComboBox.setValue(null);
        pointsField.clear();
        storyComboBox.setValue(null);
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
            e.printStackTrace();
        }
    }
}
