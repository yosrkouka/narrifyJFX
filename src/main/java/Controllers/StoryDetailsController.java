package Controllers;

import Controllers.APIs.MangaDexAuth;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import models.Chapter;
import models.Story;
import org.kordamp.ikonli.javafx.FontIcon;
import services.ChapterService;
import services.StoryService;

import java.io.IOException;
import java.net.URL;
import models.Chapter;
import models.Enigme;
import models.Story;
import services.ChapterService;
import javafx.scene.control.TextField;
import services.StoryService;

import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class StoryDetailsController {

    @FXML private VBox chapterContainer;
    @FXML private ImageView coverPhoto;
    @FXML private Text description;
    @FXML private Button readbtn;
    @FXML private Label title;
    @FXML private Button solveEnigmaButton;
    @FXML private Button dislikebtn;
    @FXML private Button likebtn;
    @FXML
    private Button solveEnigmaButton;

    @FXML
    private TextField answerField;
    @FXML
    private Button submitAnswerButton;

    @FXML
    private Label resultatLabel;



    private Story currentStory;
    private final ChapterService chapterService = new ChapterService();
    private BorderPane mainBorderPane;

    private boolean liked = false;
    private boolean disliked = false;

    @FXML
    public void initialize() {
        FontIcon likeIcon = new FontIcon("far-heart");
        likeIcon.setIconSize(18);
        likeIcon.setIconColor(javafx.scene.paint.Color.GREY);
        likebtn.setGraphic(likeIcon);

        FontIcon dislikeIcon = new FontIcon("fas-thumbs-down");
        dislikeIcon.setIconSize(18);
        dislikeIcon.setIconColor(javafx.scene.paint.Color.GREY);
        dislikebtn.setGraphic(dislikeIcon);
    private HomeController homeController;

    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    public void setMainBorderPane(BorderPane mainBorderPane) {
        this.mainBorderPane = mainBorderPane;
    }

    public void setStoryDetails(Story story) {
        this.currentStory = story;

        title.setText(story.getTitle());
        description.setText("Description: " + story.getDescription());

        try {
            String coverPath = story.getCoverPhoto();
            if (coverPath == null || coverPath.isEmpty()) {
                coverPath = "/images/default_cover.png";
                coverPhoto.setImage(new Image(getClass().getResource(coverPath).toExternalForm()));
            } else if (coverPath.startsWith("http")) {
                coverPhoto.setImage(new Image(coverPath));
            } else {
                String localPath = "/images/" + coverPath;
                URL imageUrl = getClass().getResource(localPath);
                if (imageUrl != null) {
                    coverPhoto.setImage(new Image(imageUrl.toExternalForm()));
                } else {
                    coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.png").toExternalForm()));
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur image: " + e.getMessage());
            coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.png").toExternalForm()));
        }

        loadChapters(story);
        showRatingPopupAfterDelay(readbtn.getScene());
    }

    private void loadChapters(Story story) {
        chapterContainer.getChildren().clear();
        List<Chapter> chapters = chapterService.getChaptersByStory(story);
        MangaDexAuth service = new MangaDexAuth();
        chapters.addAll(service.fetchChapters(story.getOnlineId()));
        chapters.forEach(this::addChapterCard);
    }

    public void addChapterCard(Chapter chapter) {
        HBox chapterBox = new HBox(10);
        chapterBox.setAlignment(Pos.CENTER_LEFT);
        chapterBox.setPrefSize(700, 60);
        chapterBox.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-radius: 10; -fx-background-radius: 10;");
        chapterBox.setPadding(new Insets(10, 15, 10, 15));

        ImageView icon = new ImageView(new Image(getClass().getResourceAsStream("/icons/book.png")));
        icon.resize(30, 30);

        Label label = new Label(chapter.getTag());
        label.setStyle("-fx-font-size: 16px; -fx-font-family: 'Century';");

        Button readBtn = new Button("Read");
        readBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5;");
        readBtn.setOnAction(event -> System.out.println("Reading chapter: " + chapter.getTag()));

        Button editBtn = new Button();
        editBtn.setStyle("-fx-background-color: transparent;");
        editBtn.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/icons/edit.png"), 20, 20, true, true)));
        editBtn.setOnAction(event -> editChapter(chapter));

        Button deleteBtn = new Button();
        deleteBtn.setStyle("-fx-background-color: transparent;");
        deleteBtn.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/icons/delete.png"), 20, 20, true, true)));
        deleteBtn.setOnAction(event -> deleteChapter(chapter, chapterBox));

        HBox buttonBox = new HBox(10, editBtn, deleteBtn);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        chapterBox.getChildren().addAll(icon, label, readBtn, buttonBox);
        chapterContainer.getChildren().add(chapterBox);
        chapterBox.setOnMouseClicked(event -> openChapterDetails(chapter));
    }

    private void openChapterDetails(Chapter chapter) {
        try {
            FXMLLoader loader;
            Parent content;
            ChapterDetailsController controller;

            if (chapter.getOnlineId() == null) {
                loader = new FXMLLoader(getClass().getResource("/chapterDetails.fxml"));
                content = loader.load();
                controller = loader.getController();
                controller.setChapter(chapter);
            } else {
                loader = new FXMLLoader(getClass().getResource("/onlineChapterDetails.fxml"));
                content = loader.load();
                controller = loader.getController();
                controller.setOnlineChapter(chapter);
            }

            mainBorderPane.setCenter(content);

        } catch (IOException e) {
            System.err.println("Erreur chargement chapitre : " + e.getMessage());
        }
    }

    private void editChapter(Chapter chapter) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddChapter.fxml"));
            Parent content = loader.load();

            AddChapterController controller = loader.getController();
            controller.setMainBorderPane(mainBorderPane);
            controller.setChapterToEdit(chapter);

            mainBorderPane.setCenter(content);

        } catch (IOException e) {
            System.err.println("Erreur chargement éditeur : " + e.getMessage());
        }
    }

    @FXML
    void deleteChapter(Chapter chapter, HBox chapterBox) {
        try {
            chapterService.delete(chapter);
            chapterContainer.getChildren().remove(chapterBox);
        } catch (SQLException e) {
            System.err.println("Erreur suppression chapitre : " + e.getMessage());
        }
    }

    @FXML
    private void handleSolveEnigmaButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/solveEnigma.fxml"));
            Parent root = loader.load();
            StoryService service = new StoryService();
            Enigme enigme = StoryService.getEnigmeByStoryId(currentStory.getId());
            currentStory.setEnigme(enigme);

            // Récupération des composants via le namespace
            TextField answerField = (TextField) loader.getNamespace().get("answerField");
            Button submitAnswerButton = (Button) loader.getNamespace().get("submitAnswerButton");
            Label resultatLabel = (Label) loader.getNamespace().get("resultatLabel");

            // Création de la fenêtre
            Stage stage = new Stage();
            stage.setTitle("Résoudre l'énigme");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);


            // Logique de vérification
            submitAnswerButton.setOnAction(e -> {
                String userAnswer = answerField.getText().trim();
                if (currentStory != null && currentStory.getEnigme() != null) {
                    String bonneReponse = currentStory.getEnigme().getReponseC();
                    if (userAnswer.equalsIgnoreCase(bonneReponse)) {
                        resultatLabel.setText("✅ Bonne réponse !");
                        homeController.displayTimedNotification("✅ vous avez gagnez une recompense !");
                    } else {
                        resultatLabel.setText("❌ Mauvaise réponse.");
                    }
                } else if (currentStory == null){
                    resultatLabel.setText("⚠️ histoire inaccessible.");
                }else{
                    resultatLabel.setText("⚠️ enigme inaccessible.");
                }

            });

            stage.showAndWait();

        } catch (IOException e) {
            System.err.println("Erreur lors de la résolution d'énigme : " + e.getMessage());
        }
    }

    @FXML
    void handleLikes(ActionEvent event) {
        FontIcon likeIcon = (FontIcon) likebtn.getGraphic();
        FontIcon dislikeIcon = (FontIcon) dislikebtn.getGraphic();

        if (!liked && !disliked) {
            liked = true;
            likeIcon.setIconLiteral("fas-heart");
            likeIcon.setIconColor(javafx.scene.paint.Color.RED);
            currentStory.setLikes(currentStory.getLikes() + 1);

        } else if (disliked) {
            disliked = false;
            liked = true;
            currentStory.setDislikes(currentStory.getDislikes() - 1);
            currentStory.setLikes(currentStory.getLikes() + 1);
            dislikeIcon.setIconColor(javafx.scene.paint.Color.GREY);
            likeIcon.setIconLiteral("fas-heart");
            likeIcon.setIconColor(javafx.scene.paint.Color.RED);

        } else if (liked) {
            liked = false;
            currentStory.setLikes(currentStory.getLikes() - 1);
            likeIcon.setIconLiteral("far-heart");
            likeIcon.setIconColor(javafx.scene.paint.Color.GREY);
        }
    }

    @FXML
    void handleDislikes(ActionEvent event) {
        FontIcon likeIcon = (FontIcon) likebtn.getGraphic();
        FontIcon dislikeIcon = (FontIcon) dislikebtn.getGraphic();

        if (!disliked && !liked) {
            disliked = true;
            dislikeIcon.setIconColor(javafx.scene.paint.Color.DODGERBLUE);
            currentStory.setDislikes(currentStory.getDislikes() + 1);

        } else if (liked) {
            liked = false;
            disliked = true;
            currentStory.setLikes(currentStory.getLikes() - 1);
            currentStory.setDislikes(currentStory.getDislikes() + 1);
            likeIcon.setIconLiteral("far-heart");
            likeIcon.setIconColor(javafx.scene.paint.Color.GREY);
            dislikeIcon.setIconColor(javafx.scene.paint.Color.DODGERBLUE);

        } else if (disliked) {
            disliked = false;
            currentStory.setDislikes(currentStory.getDislikes() - 1);
            dislikeIcon.setIconColor(javafx.scene.paint.Color.GREY);
        }
    }

    public void showRatingPopupAfterDelay(Scene scene) {
        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(event -> showRatingPopup());
        delay.play();
    }

    private void showRatingPopup() {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Rate this Story");
        alert.setHeaderText("Did you enjoy the story?");

        HBox starsBox = new HBox(10);
        for (int i = 1; i <= 5; i++) {
            final int rating = i;
            ImageView star = new ImageView(new Image(getClass().getResourceAsStream("/icons/star_empty.png")));
            star.setFitHeight(30);
            star.setFitWidth(30);
            star.setOnMouseEntered(e -> highlightStars(starsBox, rating));
            star.setOnMouseClicked(e -> {
                try {
                    setRating(currentStory, rating, 8);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                alert.close();
            });
            starsBox.getChildren().add(star);
        }

        alert.getDialogPane().setContent(starsBox);
        alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        alert.show();
    }

    private void setRating(Story story, int rating, int userId) throws SQLException {
        StoryService storyService = new StoryService();
        storyService.setRating(story, rating, userId);
    }

    private void highlightStars(HBox starsBox, int upTo) {
        for (int i = 0; i < starsBox.getChildren().size(); i++) {
            ImageView star = (ImageView) starsBox.getChildren().get(i);
            String path = (i < upTo) ? "/icons/star_filled.png" : "/icons/star_empty.png";
            star.setImage(new Image(getClass().getResourceAsStream(path)));
        }
    }
}
