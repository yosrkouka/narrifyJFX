package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import models.Story;
import services.StoryService;

public class AddStoryController {

    @FXML
    private TextField authorField;

    @FXML
    private TextField authorField1;

    @FXML
    private TextArea descriptionField;

    @FXML
    private VBox formContainer;


    @FXML
    private Button home;

    @FXML
    private TextField searchField;

    @FXML
    private TextField titleField;
    @FXML
    private ComboBox<String> genreCombo;

    @FXML
    private ComboBox<String> statusCombo;
    private Story storyToEdit = null;

    public void redirectToHome(ActionEvent actionEvent) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Home.fxml"));
            Parent addStoryView = loader.load();

            Scene scene = ((Node) actionEvent.getSource()).getScene();
            Stage stage = (Stage) scene.getWindow();
            stage.setScene(new Scene(addStoryView));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    void setActive(MouseEvent event) {

    }

    @FXML
    void createStory(ActionEvent event) {
        if (genreCombo.getItems().isEmpty()) {
            genreCombo.getItems().addAll("Fantasy", "Sci-Fi", "Mystery", "Romance");
        }
        if (statusCombo.getItems().isEmpty()) {
            statusCombo.getItems().addAll("Finished", "Unfinished");
        }

        String title = titleField.getText();
        Story story = getStory(title);

        // Optional: set the logged-in user
        // story.setCreator(Session.getCurrentUser());

        StoryService storyService = new StoryService();

        try {
            if (storyToEdit != null) {
                // EDIT mode
                story.setId(storyToEdit.getId()); // keep the same ID
                storyService.update(story);
                System.out.println("Story updated successfully!");
            } else {
                // CREATE mode
                storyService.create(story);
                System.out.println("Story added successfully!");
            }
            // Optionally redirect or refresh UI
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private Story getStory(String title) {
        String author = authorField.getText();
        String description = descriptionField.getText();
        String coverPhoto = authorField1.getText(); // Rename this to coverPhotoField!
        String genre = (String) genreCombo.getValue();
        String status = (String) statusCombo.getValue();
        Date publishDate = new Date(); // System date

        // Optional: input validation here

        Story story = new Story();
        story.setTitle(title);
        story.setAuthor(author);
        story.setDescription(description);
        story.setCoverPhoto(coverPhoto);
        story.setGenre(genre);
        story.setStatus(status);
        story.setPublishDate(publishDate);
        return story;
    }

    public void setStoryToEdit(Story currentStory) {
        this.storyToEdit = currentStory;

        // Pre-fill form
        titleField.setText(currentStory.getTitle());
        authorField.setText(currentStory.getAuthor());
        descriptionField.setText(currentStory.getDescription());
        genreCombo.setValue(currentStory.getGenre());
        statusCombo.setValue(currentStory.getStatus());
    }
}

