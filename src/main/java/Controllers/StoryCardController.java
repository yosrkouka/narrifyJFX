package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import models.Bookmark;
import models.Chapter;
import models.RatingStory;
import models.Story;
import services.BookmarkService;
import services.ChapterService;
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
    private Label genre;
    @FXML
    private AnchorPane cardRoot;
    private Story currentStory;

    @FXML
    private Button addChapterbtn;


    private BorderPane mainBorderPane;
    private HomeController homeController;

    public void setMainBorderPane(BorderPane mainBorderPane) {
        this.mainBorderPane = mainBorderPane;
    }

    public void setData(Story story) {
        this.currentStory = story;

        // Set the title
        title.setText(story.getTitle());

        // Set the description
        description.setText(story.getDescription());

        // Set the genre if available
        if (genre != null && story.getGenre() != null) {
            genre.setText(story.getGenre());
        }

        // Set the author or a default value
        if (story.getAuthor() != null) {
            author.setText(story.getAuthor());
        } else {
            author.setText("Online Source"); // Fallback for API stories
        }

        // Load and set the cover image
        try {
            if (story.getCoverPhoto() != null && story.getCoverPhoto().startsWith("http")) {
                // Online image from API
                Image image = new Image(story.getCoverPhoto(), true);
                coverPhoto.setImage(image);
                System.out.println("image url: " + story.getCoverPhoto());
            } else if (story.getCoverPhoto() != null) {
                // Local image
                File imageFile = new File("images/" + story.getCoverPhoto());
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    coverPhoto.setImage(image);
                } else {
                    coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.jpg").toExternalForm()));
                }
            } else {
                coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.jpg").toExternalForm()));
            }
        } catch (Exception e) {
            e.printStackTrace();
            coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.jpg").toExternalForm()));
        }

        // Set the ratings if available
        if (story.getRatings() != null && !story.getRatings().isEmpty()) {
            double avg = story.getRatings().stream().mapToInt(RatingStory::getScore).average().orElse(0);
            int stars = (int) Math.round(avg);
            starLabel.setText("★★★★★".substring(0, stars) + "☆☆☆☆☆".substring(0, 5 - stars));
        } else {
            starLabel.setText("☆☆☆☆☆");
        }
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
            mainBorderPane.setCenter(root);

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
            controller.setHomeController(this.homeController);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private ProgressBar progressBar;

    public void setProgress(double progress) {
        progressBar.setProgress(progress*0.1);
    }

    @FXML
    void redirectToChapter(MouseEvent event) {
        try {

            BookmarkService bookmarkService = new BookmarkService();
            Bookmark bookmark = bookmarkService.getBookmarkByStoryId(currentStory.getId());

            if (bookmark != null) {
                int chapterId = bookmark.getChapterId();
                ChapterService chapterService = new ChapterService();
                Chapter chapter = chapterService.getChapterById(chapterId);

                if (chapter != null) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/ChapterDetails.fxml"));
                    Parent root = loader.load();

                    ChapterDetailsController controller = loader.getController();
                    controller.setChapter(chapter);

                    controller.setMainBorderPane(this.mainBorderPane);
                    mainBorderPane.setCenter(root);
                } else {
                    System.err.println("Chapter not found for ID: " + chapterId);
                }
            } else {
                System.err.println("No bookmark found for this story.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}