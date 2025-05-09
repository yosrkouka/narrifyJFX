package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import models.Story;
import services.StoryService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Date;

public class AddStoryController {

    @FXML
    private Button addStorybtn;

    @FXML
    private Label authorErrorLabel;

    @FXML
    private TextField authorField;

    @FXML
    private Label descriptionErrorLabel;

    @FXML
    private TextArea descriptionField;

    @FXML
    private ComboBox<String> genreCombo;

    @FXML
    private Label genreErrorLabel;

    @FXML
    private Label photoErrorLabel;

    @FXML
    private ImageView coverPhoto;

    @FXML
    private ComboBox<String> statusCombo;

    @FXML
    private Label statusErrorLabel;

    @FXML
    private Label titleErrorLabel;

    @FXML
    private TextField titleField;

    @FXML
    private Button uploadImageButton;

    private Story storyToEdit = null;
    private Story story;

    public void initialize() {
        story = new Story();
        genreCombo.getItems().addAll("Aventure", "Science-fiction", "Romance", "Horreur", "Comédie", "Fantasy");
        statusCombo.getItems().addAll("Brouillon", "Publié", "Archivé");
    }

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
    void createStory(ActionEvent event) {
        // 1. Reset error messages
        resetErrorMessages();

        // 2. Get the input values
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String description = descriptionField.getText().trim();
        String genre = genreCombo.getValue();
        String status = statusCombo.getValue();

        boolean valid = true;

        // 3. Validation checks
        if (title.isEmpty()) {
            titleErrorLabel.setText("Le titre est obligatoire.");
            valid = false;
        }

        if (author.isEmpty()) {
            authorErrorLabel.setText("L'auteur est obligatoire.");
            valid = false;
        }

        if (description.isEmpty()) {
            descriptionErrorLabel.setText("La description est obligatoire.");
            valid = false;
        }

        if (genre == null || genre.isEmpty()) {
            genreErrorLabel.setText("Veuillez sélectionner un genre.");
            valid = false;
        }

        if (status == null || status.isEmpty()) {
            statusErrorLabel.setText("Veuillez sélectionner un statut.");
            valid = false;
        }
        if (story.getPublishDate() == null) {
            story.setPublishDate(new Date());
        }

        if (!valid) return; // Stop if there are errors

        // 4. Create the Story object

        story.setTitle(title);
        story.setAuthor(author);
        story.setDescription(description);
        story.setGenre(genre);
        story.setStatus(status);

        // 5. Save the cover photo path if available
        if (story.getCoverPhoto() == null || story.getCoverPhoto().isEmpty()) {
            photoErrorLabel.setText("Veuillez télécharger une photo de couverture.");
            return;
        }

        // 6. Save the story to the database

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

                story.setId(storyToEdit.getId());
                storyService.update(story);
                showToast("Histoire mise à jour avec succès !");
            } else {
                storyService.create(story);
                showToast("Histoire ajoutée avec succès !");
            }

            resetForm();
        } catch (SQLException e) {
            e.printStackTrace();
            showToast("Erreur lors de l'enregistrement.");
        }
    }

    private void resetErrorMessages() {
        titleErrorLabel.setText("");
        authorErrorLabel.setText("");
        descriptionErrorLabel.setText("");
        genreErrorLabel.setText("");
        statusErrorLabel.setText("");
        photoErrorLabel.setText(""); // Placeholder for image error
    }

    private void resetForm() {
        // Clear all input fields
        titleField.clear();
        authorField.clear();
        descriptionField.clear();
        genreCombo.setValue(null);
        statusCombo.setValue(null);
        coverPhoto.setImage(null); // Clear the image
    }

    @FXML
    private void handleImageUpload(ActionEvent event) {
        if (story == null) {
            story = new Story();
        }

        FileChooser fileChooser = new FileChooser();
        FileChooser.ExtensionFilter imgFilter = new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif");
        fileChooser.getExtensionFilters().add(imgFilter);

        Stage stage = (Stage) uploadImageButton.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            Image image = new Image(file.toURI().toString());
            coverPhoto.setImage(image);

            try {
                // Set a folder where to save the images
                Path folderPath = Paths.get("images");
                Files.createDirectories(folderPath); // Make sure the folder exists

                // Build the final destination path inside 'cover_photos'
                Path destinationPath = folderPath.resolve(file.getName());

                // Save the file
                Files.copy(file.toPath(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

                // Save the relative path to the story
                story.setCoverPhoto(file.getName());

            } catch (IOException e) {
                e.printStackTrace();
                showToast("Erreur lors de l'enregistrement de l'image.");
            }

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


    private void showToast(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();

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

        // Pre-fill form with story details for editing
        titleField.setText(currentStory.getTitle());
        authorField.setText(currentStory.getAuthor());
        descriptionField.setText(currentStory.getDescription());
        genreCombo.setValue(currentStory.getGenre());
        statusCombo.setValue(currentStory.getStatus());
    }


}
