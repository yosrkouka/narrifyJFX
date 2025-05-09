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
        String tag = tagField.getText();
        String content = contentArea.getText();
        boolean locked = lockedCheckbox.isSelected();
        Story selectedStory = storyComboBox.getValue();

        // Create a new Chapter object
        Chapter chapter = new Chapter();
        chapter.setTag(tag);
        chapter.setContent(content);
        chapter.setLocked(locked);
        chapter.setStory(selectedStory != null ? selectedStory : storyForChapter);

        // Instantiate the ChapterService
        ChapterService chapterService = new ChapterService();

        try {
            if (chapterToEdit != null) { // If there is a chapter to edit, update it
                chapter.setId(chapterToEdit.getId());  // Use the same ID to update the chapter
                chapterService.update(chapter);  // Call the service to update the chapter
                showAlert(Alert.AlertType.INFORMATION, "Success", "Chapter updated successfully!");
            } else { // If there is no chapter to edit, create a new one
                chapterService.create(chapter);  // Call the service to create a new chapter
                showAlert(Alert.AlertType.INFORMATION, "Success", "Chapter added successfully!");
            }

            // Reset the form after submission
            resetForm();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Database error occurred!");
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
