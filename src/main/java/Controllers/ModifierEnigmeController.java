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

public class ModifierEnigmeController {

    @FXML
    private TextField descriptionField;

    @FXML
    private TextField reponseCField;

    @FXML
    private ComboBox<String> difficulteComboBox;

    @FXML
    private TextField pointsField;

    @FXML
    private ComboBox<Story> storyComboBox;

    private EnigmeServices enigmeService;
    private StoryService storyService;
    private Enigme enigmeAModifier;

    @FXML
    public void initialize() throws SQLException {
        enigmeService = new EnigmeServices();
        storyService = new StoryService();
        
        // Initialiser la liste des difficultés
        difficulteComboBox.getItems().addAll("1", "2", "3","4","5");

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

    public void initData(Enigme enigme) {
        this.enigmeAModifier = enigme;
        descriptionField.setText(enigme.getDescription());
        reponseCField.setText(enigme.getReponseC());
        difficulteComboBox.setValue(enigme.getDifficulte());
        pointsField.setText(String.valueOf(enigme.getPoints()));
        
        // Sélectionner l'histoire associée à l'énigme
        if (enigme.getStory() != null) {
            storyComboBox.setValue(enigme.getStory());
        }
    }

    @FXML
    void validerModification(ActionEvent event) {
        if (descriptionField.getText().isEmpty() || reponseCField.getText().isEmpty() ||
            difficulteComboBox.getValue() == null || pointsField.getText().isEmpty() ||
            storyComboBox.getValue() == null) {
            showAlert("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        try {
            int points = Integer.parseInt(pointsField.getText());
            enigmeAModifier.setDescription(descriptionField.getText());
            enigmeAModifier.setReponseC(reponseCField.getText());
            enigmeAModifier.setDifficulte(difficulteComboBox.getValue());
            enigmeAModifier.setPoints(points);

            enigmeAModifier.setStory(storyComboBox.getValue());

            enigmeService.update(enigmeAModifier);
            showAlert("Succès", "Énigme modifiée avec succès");
            retourListeEnigmes(event);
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
