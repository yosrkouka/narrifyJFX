package Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import models.Story;
import services.StoryService;

import java.io.IOException;
import java.sql.SQLException;

public class StoryCardController {

    @FXML
    private Label author;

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
    private ImageView addChapterbtn;

    public void setData(Story story) {
        this.currentStory = story;
        title.setText(story.getTitle());
        author.setText(story.getAuthor());
        description.setText(story.getDescription());

        // Load image
        try {
            if (story.getCoverPhoto() != null && !story.getCoverPhoto().isEmpty()) {
                // Get image from the "resources/images" folder
                String imagePath = "/images/" + story.getCoverPhoto(); // e.g., "cover1.jpg"
                Image image = new Image(getClass().getResource(imagePath).toExternalForm());
                coverPhoto.setImage(image);
            } else {
                // Fallback default image
                coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.png").toExternalForm()));
            }
        } catch (Exception e) {
            System.err.println("Image not found: " + story.getCoverPhoto());
            e.printStackTrace();
            coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.png").toExternalForm()));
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
    void redirectToAddChapter(MouseEvent event) {

    }

}