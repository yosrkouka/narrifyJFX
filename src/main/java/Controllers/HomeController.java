package Controllers;

import Controllers.APIs.DesktopClient;
import Controllers.APIs.MangaDexAuth;
import Controllers.templates.ImageUploaderController;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.animation.SequentialTransition; // For SequentialTransition
import javafx.geometry.Bounds;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import models.Bookmark;
import models.Chapter;
import models.Story;
import models.User;
import org.example.MainFx;
import org.json.JSONObject;
import services.BookmarkService;
import services.ChapterService;
import services.StoryService;
import javafx.animation.TranslateTransition;
public class HomeController {

    @FXML
    private Button home;

    @FXML
    private TextField searchField;
    @FXML
    private HBox recentlyAdded;
    @FXML
    private BorderPane mainBorderPane;
    private DesktopClient client;
    @FXML
    private ImageView notificationIcon;
    @FXML
    private Button notificationIconbtn;
    @FXML private StackPane notificationBadge;
    @FXML private Label notificationCounter;

    @FXML
    private Label timedNotificationLabel;
    @FXML private StackPane notificationContainer;
    @FXML
    private Button randomStory;
    @FXML
    private VBox onlineContainer;

    @FXML
    void SearchStory(ActionEvent event) {

    }
    @FXML
    private Button addStorybtn;
    public void setMainBorderPane(BorderPane mainBorderPane) {
        this.mainBorderPane = mainBorderPane;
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
    void redirectToDashboard(ActionEvent event) throws IOException {
        // Load the FXML for the new page
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/homeDashboard.fxml"));
        Parent root = loader.load();

        // Create a new Stage (window)
        Stage newStage = new Stage();
        newStage.setTitle("Dashboard"); // Set title for the new window

        // Set the scene and show the new window
        Scene newScene = new Scene(root);
        newStage.setScene(newScene);
        newStage.show();
    }

    @FXML
    void setActive(MouseEvent event) {

    }
    @FXML
    private TilePane storyDisplay;
     // Matches fx:id in Home.fxml

    private final StoryService storyService = new StoryService(); // or inject if using DI

    @FXML
    public void initialize() throws Exception {
        User currentUser= new User(4,"kouka");
        try {
            client = new DesktopClient(new URI("ws://localhost:8887"),this);
            client.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            List<Story> stories = storyService.getAll();
            BookmarkService bookmarkService = new BookmarkService();
            ChapterService chapterService= new ChapterService();
            // 1. Show the 3 most recent stories in recentlyAdded (StoryCardv2.fxml)
            List<Bookmark> bookmarks = bookmarkService.getBookmarksByUserId(currentUser.getId());


            for (Bookmark bookmark : bookmarks) {


                Chapter bookmarkedChapter = chapterService.getChapterById(bookmark.getChapterId());
                Story story = storyService.getStoryById(bookmark.getStoryId());

                if (story == null || bookmarkedChapter == null) continue;

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCardv2.fxml"));
                AnchorPane card = loader.load();

                StoryCardController controller = loader.getController();
                controller.setData(story);

                // Progress = bookmarked chapter number / (total chapters - 1)
                int chapterNumber = 5; // assuming this starts from 0 or 1
                int totalChapters = story.getChapters().size();
                double progress = totalChapters > 1 ? (double) chapterNumber / (totalChapters - 1) : 1.0;

                controller.setProgress(progress);

              /*  card.setOnMouseClicked(event -> {
                    openChapterDetails(bookmarkedChapter);
                });*/

                recentlyAdded.getChildren().add(card);

            }


            // 2. Show all stories in main flowpane (StoryCard.fxml)
            MangaDexAuth mangaDexService = new MangaDexAuth();
            stories.addAll(mangaDexService.fetchOnlineStories());
            for (Story story : stories) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCard.fxml"));
                AnchorPane card = loader.load();

                StoryCardController controller = loader.getController();
                controller.setData(story);
                controller.setMainBorderPane(this.mainBorderPane);
                storyDisplay.setOrientation(Orientation.HORIZONTAL);
                storyDisplay.setPrefColumns(5); // this only works if there's width
                storyDisplay.setPrefTileWidth(240); // must match your card width
                storyDisplay.setPrefWidth(5 * 240 + 40); // 5 cards + spacing

                storyDisplay.setVgap(30); // space between rows
                storyDisplay.setHgap(10); // space between columns

                storyDisplay.getChildren().add(card);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        timedNotificationLabel.setVisible(false);
        timedNotificationLabel.setManaged(false); // This prevents it from affecting layout
        timedNotificationLabel.getStyleClass().add("timed-notification");
        notificationPanel.setTranslateY(40);
        notificationPanel.setVisible(false);
        notificationPanel.setManaged(false);

        // Initialize timed notification label
        timedNotificationLabel.setTranslateY(-30);
        timedNotificationLabel.setVisible(false);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                filterStories(newValue);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });


        //MangaDexAuth.fetchMangaList(MainFx.accessToken);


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


    @FXML
    private VBox notificationPanel;



    private int unreadNotifications = 0; // To keep track of unread notifications

    @FXML
    void toggleNotificationPanel() {
        if (notificationPanel == null) return;

        // Bring to front when showing
        if (!notificationPanel.isVisible()) {
            notificationContainer.toFront();
            notificationPanel.toFront();
        }

        boolean isVisible = notificationPanel.isVisible();
        TranslateTransition transition = new TranslateTransition(Duration.millis(300), notificationPanel);

        if (isVisible) {
            transition.setToY(-notificationPanel.getHeight());
        } else {
            notificationPanel.setTranslateY(0);
            transition.setFromY(-notificationPanel.getHeight());
            transition.setToY(40);
        }

        transition.setOnFinished(e -> {
            notificationPanel.setVisible(!isVisible);
            notificationPanel.setManaged(!isVisible);
        });

        notificationPanel.setVisible(true);
        notificationPanel.setManaged(true);
        transition.play();
    }

    @FXML
    public void displayTimedNotification(String message) {
        Platform.runLater(() -> {
            // Make sure the label is ready and properly initialized
            if (timedNotificationLabel == null) return;

            // Set the text first so we can calculate proper width
            timedNotificationLabel.setText(message);
            timedNotificationLabel.applyCss();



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

    @FXML
    public void displayPersistentNotification(String message) {
        Platform.runLater(() -> {
            notificationContainer.toFront();

            unreadNotifications++;
            notificationCounter.setText(String.valueOf(unreadNotifications));
            notificationBadge.setVisible(true);

            // Create a nicely styled notification item
            VBox notificationItem = new VBox();
            notificationItem.getStyleClass().add("notification-item");
            notificationItem.setSpacing(5);

            Label messageLabel = new Label(message);
            messageLabel.getStyleClass().add("notification-message");
            messageLabel.setWrapText(true);
            messageLabel.setMaxWidth(280);

            Label timeLabel = new Label(java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")));
            timeLabel.getStyleClass().add("timestamp");

            notificationItem.getChildren().addAll(messageLabel, timeLabel);

            // Add to top of notification panel
            notificationPanel.getChildren().add(0, notificationItem);

            // Auto-scroll to top
            notificationPanel.requestLayout();
        });
    }

    // Method to update the unread notification count on the icon
    private void updateNotificationBadge() {
        // If the number of unread notifications is greater than 0, show the badge
        if (unreadNotifications > 0) {
            notificationIconbtn.setText(String.valueOf(unreadNotifications));
            notificationIconbtn.setStyle("-fx-font-size: 16px; -fx-background-color: red; -fx-text-fill: white; -fx-padding: 2 6 2 6;");
        } else {
            notificationIconbtn.setText("");
            notificationIconbtn.setStyle("");  // Remove badge style if no notifications
        }
    }

    @FXML
    void handleRandomStory(ActionEvent event) throws SQLException, IOException {
        suggestRandomStory();
    }

    private void suggestRandomStory() throws SQLException, IOException {
        StoryService storiesService = new StoryService();
        List<Story> stories = storiesService.getAll();
        // Assume this method returns a list of story titles or objects
        Random random = new Random();
        int randomIndex = random.nextInt(stories.size());
        Story suggestedStory = stories.get(randomIndex);
        displaySuggestedStory(suggestedStory);
    }

    private void displaySuggestedStory(Story suggestedStory) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCard.fxml"));
        Parent root = loader.load();

        // Get the controller from the loader
        StoryCardController cardController = loader.getController();

        // Now it's safe to call setData()
        cardController.setData(suggestedStory);

        // Create a new Stage (window)
        Stage newStage = new Stage();
        newStage.setTitle("Your Random Story");

        Scene newScene = new Scene(root);
        newStage.setScene(newScene);
        newStage.show();
    }

    private List<Story> allStories = new ArrayList<>();

    private void filterStories(String query) throws SQLException {
        storyDisplay.getChildren().clear();

        String lowerCaseQuery = query.toLowerCase();
        List<Story> stories = storyService.getAll();

        allStories = stories;
        for (Story story : allStories) {
            if (
                    (story.getTitle() != null && story.getTitle().toLowerCase().contains(lowerCaseQuery)) ||
                            (story.getAuthor() != null && story.getAuthor().toLowerCase().contains(lowerCaseQuery)) ||
                            (story.getGenre() != null && story.getGenre().toLowerCase().contains(lowerCaseQuery))
            ) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCard.fxml"));
                    AnchorPane card = loader.load();

                    StoryCardController controller = loader.getController();
                    controller.setData(story);
                    controller.setMainBorderPane(this.mainBorderPane);

                    storyDisplay.getChildren().add(card);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

        }
    }

}
