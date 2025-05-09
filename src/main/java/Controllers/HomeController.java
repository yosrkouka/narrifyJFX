package Controllers;

import Controllers.APIs.DesktopClient;
import Controllers.APIs.MangaDexAuth;
import javafx.animation.*;
import Controllers.templates.ImageUploaderController;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import models.Bookmark;
import models.Chapter;
import models.Story;
import models.User;
import services.BookmarkService;
import services.ChapterService;
import services.StoryService;
import utils.Session;
import java.io.IOException;
import java.net.URI;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class HomeController {

    @FXML private Button home, addStorybtn, notificationIconbtn, randomStory;
    @FXML private TextField searchField;
    @FXML private HBox recentlyAdded;
    @FXML private BorderPane mainBorderPane;
    @FXML private ImageView notificationIcon;
    @FXML private StackPane notificationBadge, notificationContainer;
    @FXML private Label notificationCounter, timedNotificationLabel;
    @FXML private VBox onlineContainer, notificationPanel;
    @FXML private TilePane storyDisplay;

    private Button activeButton = null;
    private DesktopClient client;
    private final StoryService storyService = new StoryService();
    private int unreadNotifications = 0;
    private List<Story> allStories = new ArrayList<>();

    @FXML
    public void initialize() {

        User currentUser = Session.getCurrentUser();

        try {
            client = new DesktopClient(new URI("ws://localhost:8887"), this);
            client.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        initNotificationUI();

        try {
            displayBookmarks(currentUser);
            displayAllStories();
        } catch (Exception e) {
            e.printStackTrace();
        }

        searchField.textProperty().addListener((observable, oldVal, newVal) -> {
            try {
                filterStories(newVal);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void initNotificationUI() {
        timedNotificationLabel.setVisible(false);
        timedNotificationLabel.setManaged(false);
        timedNotificationLabel.getStyleClass().add("timed-notification");
        timedNotificationLabel.setTranslateY(-30);

        notificationPanel.setTranslateY(40);
        notificationPanel.setVisible(false);
        notificationPanel.setManaged(false);
    }

    private void displayBookmarks(User user) throws SQLException, IOException {
        List<Bookmark> bookmarks = new BookmarkService().getBookmarksByUserId(user.getId());
        ChapterService chapterService = new ChapterService();

        for (Bookmark bookmark : bookmarks) {
            Chapter bookmarkedChapter = chapterService.getChapterById(bookmark.getChapterId());
            Story story = storyService.getStoryById(bookmark.getStoryId());

            if (story == null || bookmarkedChapter == null) continue;

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCardv2.fxml"));
            AnchorPane card = loader.load();

            StoryCardController controller = loader.getController();
            controller.setData(story);

            int chapterNumber = 5; // You may replace with bookmarkedChapter.getNumber()
            int totalChapters = story.getChapters().size();
            double progress = totalChapters > 1 ? (double) chapterNumber / (totalChapters - 1) : 1.0;

            controller.setProgress(progress);
            recentlyAdded.getChildren().add(card);
        }
    }

    private void displayAllStories() throws Exception {
        List<Story> stories = storyService.getAll();
        stories.addAll(new MangaDexAuth().fetchOnlineStories());

        storyDisplay.setOrientation(Orientation.HORIZONTAL);
        storyDisplay.setPrefColumns(5);
        storyDisplay.setPrefTileWidth(240);
        storyDisplay.setPrefWidth(5 * 240 + 40);
        storyDisplay.setVgap(30);
        storyDisplay.setHgap(10);

        for (Story story : stories) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCard.fxml"));
            AnchorPane card = loader.load();

            StoryCardController controller = loader.getController();
            controller.setData(story);
            controller.setMainBorderPane(this.mainBorderPane);

            storyDisplay.getChildren().add(card);
        }
    }

    @FXML
    void redirectToHome(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Home.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    void redirectToDashboard(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/homeDashboard.fxml"));
        Stage newStage = new Stage();
        newStage.setTitle("Dashboard");
        newStage.setScene(new Scene(root));
        newStage.show();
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

    @FXML
    void redirectToEnigme(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AfficherEnigme.fxml"));
            Parent enigmeContent = loader.load();
            mainBorderPane.setCenter(enigmeContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void toggleNotificationPanel() {
        if (notificationPanel == null) return;

        boolean isVisible = notificationPanel.isVisible();
        TranslateTransition transition = new TranslateTransition(Duration.millis(300), notificationPanel);

        if (isVisible) {
            transition.setToY(-notificationPanel.getHeight());
        } else {
            notificationContainer.toFront();
            notificationPanel.toFront();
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

    public void displayTimedNotification(String message) {
        Platform.runLater(() -> {
            if (timedNotificationLabel == null) return;

            timedNotificationLabel.setText(message);
            timedNotificationLabel.applyCss();
            timedNotificationLabel.setOpacity(0);
            timedNotificationLabel.setVisible(true);
            timedNotificationLabel.setManaged(true);
            timedNotificationLabel.toFront();

            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), timedNotificationLabel);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);

            PauseTransition pause = new PauseTransition(Duration.seconds(3));

            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), timedNotificationLabel);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);

            SequentialTransition sequence = new SequentialTransition(fadeIn, pause, fadeOut);
            sequence.setOnFinished(e -> timedNotificationLabel.setVisible(false));
            sequence.play();
        });
    }

    public void displayPersistentNotification(String message) {
        Platform.runLater(() -> {
            notificationContainer.toFront();
            unreadNotifications++;
            notificationCounter.setText(String.valueOf(unreadNotifications));
            notificationBadge.setVisible(true);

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
            notificationPanel.getChildren().add(0, notificationItem);
        });
    }

    private void updateNotificationBadge() {
        if (unreadNotifications > 0) {
            notificationIconbtn.setText(String.valueOf(unreadNotifications));
            notificationIconbtn.setStyle("-fx-font-size: 16px; -fx-background-color: red; -fx-text-fill: white; -fx-padding: 2 6 2 6;");
        } else {
            notificationIconbtn.setText("");
            notificationIconbtn.setStyle("");
        }
    }

    @FXML
    void handleRandomStory(ActionEvent event) throws SQLException, IOException {
        List<Story> stories = storyService.getAll();
        if (stories.isEmpty()) return;

        Story randomStory = stories.get(new Random().nextInt(stories.size()));
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCard.fxml"));
        Parent root = loader.load();
        StoryCardController cardController = loader.getController();
        cardController.setData(randomStory);

        Stage newStage = new Stage();
        newStage.setTitle("Your Random Story");
        newStage.setScene(new Scene(root));
        newStage.show();
    }

    private void filterStories(String query) throws SQLException {
        storyDisplay.getChildren().clear();
        String lowerCaseQuery = query.toLowerCase();

        allStories = storyService.getAll();
        for (Story story : allStories) {
            if ((story.getTitle() != null && story.getTitle().toLowerCase().contains(lowerCaseQuery)) ||
                    (story.getAuthor() != null && story.getAuthor().toLowerCase().contains(lowerCaseQuery)) ||
                    (story.getGenre() != null && story.getGenre().toLowerCase().contains(lowerCaseQuery))) {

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
    void setActive(MouseEvent event) {
        // Optional: implement button active styling if needed
    }

    @FXML
    void SearchStory(ActionEvent event) {
        // Already handled by text listener
    }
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
