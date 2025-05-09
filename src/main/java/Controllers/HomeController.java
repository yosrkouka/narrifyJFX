package Controllers;

import Controllers.templates.ImageUploaderController;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import models.Story;
import services.StoryService;

public class HomeController {

    @FXML
    private Button home;

    @FXML
    private TextField searchField;
    @FXML
    private HBox recentlyAdded;
    @FXML
    private BorderPane mainBorderPane;
    @FXML
    private Label timedNotificationLabel;
    @FXML
    void SearchStory(ActionEvent event) {

    }
    @FXML
    private Button addStorybtn;
    public void setMainBorderPane(BorderPane mainBorderPane) {
        this.mainBorderPane = mainBorderPane;
    }
    private HomeController homeController;

    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    @FXML
    void redirectToHome(ActionEvent event) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Home.fxml"));
        Parent root = loader.load();
       // searchField.getScene().setRoot(root);
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();


    }

    @FXML
    void setActive(MouseEvent event) {

    }
    @FXML
    private TilePane storyDisplay;
     // Matches fx:id in Home.fxml

    private final StoryService storyService = new StoryService(); // or inject if using DI

    @FXML
    public void initialize() {
        try {
            List<Story> stories = storyService.getAll();

            // 1. Show the 3 most recent stories in recentlyAdded (StoryCardv2.fxml)
            for (int i = 0; i < Math.min(5, stories.size()); i++) {
                Story story = stories.get(i);
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCardv2.fxml"));
                AnchorPane card = loader.load();

                StoryCardController controller = loader.getController();
                controller.setData(story);


                recentlyAdded.getChildren().add(card);
            }

            // 2. Show all stories in main flowpane (StoryCard.fxml)
            for (Story story : stories) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCard.fxml"));
                AnchorPane card = loader.load();

                StoryCardController controller = loader.getController();
                controller.setData(story);
                controller.setHomeController(this);
                controller.setMainBorderPane(this.mainBorderPane);

                storyDisplay.getChildren().add(card);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        timedNotificationLabel.setVisible(false);
        timedNotificationLabel.setManaged(false);

    }


    @FXML
    void redirectToAddStory(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddStory.fxml"));
            Parent addStoryContent = loader.load();

            // OPTIONAL: Access the AddStoryController if needed
            AddStoryController controller = loader.getController();
            // controller.initData(...); // Call methods if you want to pass data

            // Replace only the center content of the BorderPane
            mainBorderPane.setCenter(addStoryContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private Button activeButton = null;

    public void setActive(Button clickedButton) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-button-active");
            if (!activeButton.getStyleClass().contains("nav-button")) {
                activeButton.getStyleClass().add("nav-button");
            }
        }

        clickedButton.getStyleClass().add("nav-button-active");
        clickedButton.getStyleClass().remove("nav-button");
        activeButton = clickedButton;
    }

    @FXML
    void redirectToEnigme(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AfficherEnigme.fxml"));
            Parent addStoryContent = loader.load();

            // OPTIONAL: Access the AddStoryController if needed
            AfficherEnigmeController controller = loader.getController();
            // controller.initData(...); // Call methods if you want to pass data

            // Replace only the center content of the BorderPane
            mainBorderPane.setCenter(addStoryContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void displayTimedNotification(String message) {
        Platform.runLater(() -> {
            // Make sure the label is ready and properly initialized
            if (timedNotificationLabel == null) return;

            // Set the text first so we can calculate proper width
            timedNotificationLabel.setText(message);
           // timedNotificationLabel.applyCss();



            timedNotificationLabel.setOpacity(0);
            timedNotificationLabel.setVisible(true);
            timedNotificationLabel.setManaged(true);

            // Bring notification elements to front
            timedNotificationLabel.toFront();

            // Fade in animation
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), timedNotificationLabel);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);

            // Pause for visibility
            PauseTransition pause = new PauseTransition(Duration.seconds(3));

            // Fade out animation
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), timedNotificationLabel);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);

            // Chain animations
            SequentialTransition sequence = new SequentialTransition(fadeIn, pause, fadeOut);
            sequence.setOnFinished(e -> timedNotificationLabel.setVisible(false));

            sequence.play();
        });
    }

}
