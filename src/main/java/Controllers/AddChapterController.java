package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import models.Chapter;
import models.Story;
import services.ChapterService;
import services.StoryService;

import java.sql.SQLException;

public class AddChapterController {

    @FXML
    private TextArea contentArea;

    @FXML
    private VBox formContainer;

    @FXML
    private CheckBox lockedCheckbox;

    @FXML
    private Button saveButton;

    @FXML
    private ComboBox<Story> storyComboBox;

    @FXML
    private TextField tagField;

    private Story storyForChapter;
    private Chapter chapterToEdit = null; // ⭐ Holds chapter if we're editing

    public void setStoryForChapter(Story story) {
        this.storyForChapter = story;
    }

    public void setChapterToEdit(Chapter chapter) {
        this.chapterToEdit = chapter;

        // Pre-fill fields
        tagField.setText(chapter.getTag());
        contentArea.setText(chapter.getContent());
        lockedCheckbox.setSelected(chapter.isLocked());
        storyComboBox.setValue(chapter.getStory()); // assuming Chapter has getStory
    }
    private BorderPane mainBorderPane;

    public void setMainBorderPane(BorderPane mainBorderPane) {
        this.mainBorderPane = mainBorderPane;
    }

    @FXML
    public void initialize() {
        StoryService storyService = new StoryService();
        try {
            storyComboBox.getItems().addAll(storyService.getAll());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void createChapter(ActionEvent event) {
        // Get values from the form
        String tag = tagField.getText().trim();
        String content = contentArea.getText().trim();
        boolean locked = lockedCheckbox.isSelected();
        Story selectedStory = storyComboBox.getValue();

        // ======= VALIDATION =======
        StringBuilder validationErrors = new StringBuilder();

        if (tag.isEmpty()) {
            validationErrors.append("Le champ 'Tag' est obligatoire.\n");
        }

        if (content.isEmpty()) {
            validationErrors.append("Le champ 'Contenu' est obligatoire.\n");
        }

        if (selectedStory == null && storyForChapter == null) {
            validationErrors.append("Veuillez sélectionner une histoire pour ce chapitre.\n");
        }

        if (validationErrors.length() > 0) {
            showAlert(Alert.AlertType.WARNING, "Erreur de validation", validationErrors.toString());
            return; // Arrête l'exécution si des erreurs sont détectées
        }

        // ======= Création de l'objet Chapter =======
        Chapter chapter = new Chapter();
        chapter.setTag(tag);
        chapter.setContent(content);
        chapter.setLocked(locked);
        chapter.setStory(selectedStory != null ? selectedStory : storyForChapter);

        // ======= Appel au service =======
        ChapterService chapterService = new ChapterService();

        try {
            if (chapterToEdit != null) {
                chapter.setId(chapterToEdit.getId());
                chapterService.update(chapter);
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Chapitre mis à jour avec succès !");
            } else {
                chapterService.create(chapter);
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Chapitre ajouté avec succès !");
            }

            // Réinitialiser le formulaire
            resetForm();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Une erreur est survenue lors de l'accès à la base de données.");
        }
    }


    private void resetForm() {
        // Clear the form fields and reset chapterToEdit
        tagField.clear();
        contentArea.clear();
        lockedCheckbox.setSelected(false);
        storyComboBox.getSelectionModel().clearSelection();
        chapterToEdit = null; // Reset the chapter being edited
    }


    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
