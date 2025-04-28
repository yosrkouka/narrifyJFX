package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import models.Story;
import services.StoryService;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class StoryCardController {

    @FXML
    private Label author;
    @FXML
    private AnchorPane cardStory;
    @FXML
    private ImageView coverPhoto;

    @FXML
    private Label description;

    @FXML
    private Label starLabel;

    @FXML
    private Label title;

    @FXML
    private ImageView deletebtn;
    @FXML
    private ImageView editbtn;

    @FXML
    private AnchorPane cardRoot;
    private Story currentStory;

    @FXML
    private Button addChapterbtn;


    private BorderPane mainBorderPane;

    public void setMainBorderPane(BorderPane mainBorderPane) {
        this.mainBorderPane = mainBorderPane;
    }

    public void setData(Story story) {
        this.currentStory = story;
        title.setText(story.getTitle());
        author.setText(story.getAuthor());
        description.setText(story.getDescription());

        // Load image
        try {
            if (story.getCoverPhoto() != null && !story.getCoverPhoto().isEmpty()) {
                File imageFile = new File("images/" + story.getCoverPhoto()); // Path where uploaded images are saved
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    coverPhoto.setImage(image);
                } else {
                    // Fallback to a default image if not found
                    coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.jpg").toExternalForm()));
                }
            } else {
                // No image set, use default
                coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.jpg").toExternalForm()));
            }
        } catch (Exception e) {
            System.err.println("Error loading image: " + story.getCoverPhoto());
            e.printStackTrace();
            coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.jpg").toExternalForm()));
        }

        // Display rating using Unicode stars
        int rating = story.getRatings().size(); // 0 to 5
        String stars = "★★★★★".substring(0, rating) + "☆☆☆☆☆".substring(0, 5 - rating);
        starLabel.setText(stars);
    }


    @FXML
    void delete(MouseEvent event) {
        try {
            // Call DAO to delete from DB
            StoryService dao = new StoryService(); // or inject this
            dao.delete(currentStory);

            // Optionally, remove from UI
            // Example: remove this card from parent container
         //   deletebtn.getScene().lookup("#storyContainer").lookupAll(".story-card").remove(this);
            ((Pane) cardRoot.getParent()).getChildren().remove(cardRoot); // remove UI
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    @FXML
    void redirectToEdit(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddStory.fxml"));
            Parent root = loader.load();

            // Access the AddStoryController and pass the current story
            AddStoryController controller = loader.getController();
            controller.setStoryToEdit(currentStory); // Make sure this exists

            // Get the current stage from the event source
            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            currentStage.setScene(new Scene(root));
            currentStage.setTitle("Edit Story");
            currentStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    void redirectToAddChapter(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddChapter.fxml"));
            Parent root = loader.load();

            // Access controller and pass the story
            AddChapterController controller = loader.getController();
            controller.setStoryForChapter(currentStory); // ✅ Now correctly uses the story from setData()
            mainBorderPane.setCenter(root);
            // Show the AddChapter view
           

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void redirectToStoryDetails(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryDetails.fxml"));
            Parent root = loader.load();

            StoryDetailsController controller = loader.getController();
            Story selectedStory = currentStory;
            controller.setStoryDetails(selectedStory);
            controller.setMainBorderPane(this.mainBorderPane);
            // 💥 Voilà la ligne clé : on change juste le contenu du BorderPane
            mainBorderPane.setCenter(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }




}