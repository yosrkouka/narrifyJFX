package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
            String imagePath = (story.getCoverPhoto() != null && !story.getCoverPhoto().isEmpty())
                    ? "/images/" + story.getCoverPhoto()
                    : "/images/default_cover.png";

            Image image = new Image(getClass().getResource(imagePath).toExternalForm());
            coverPhoto.setImage(image);

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de l'image: " + e.getMessage());
            coverPhoto.setImage(new Image(getClass().getResource("/images/default_cover.png").toExternalForm()));
        }

        loadChapters(story);
    }

    private void loadChapters(Story story) {
        chapterContainer.getChildren().clear();

        List<Chapter> chapters = chapterService.getChaptersByStory(story);
        chapters.forEach(this::addChapterCard);
    }

    public void addChapterCard(Chapter chapter) {
        HBox chapterBox = new HBox(10);
        chapterBox.setAlignment(Pos.CENTER_LEFT);
        chapterBox.setPrefHeight(60);
        chapterBox.setPrefWidth(700);
        chapterBox.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-radius: 10; -fx-background-radius: 10;");
        chapterBox.setPadding(new Insets(10, 15, 10, 15));

        ImageView icon = new ImageView(new Image(getClass().getResourceAsStream("/icons/book.png")));
        icon.setFitHeight(30);
        icon.setFitWidth(30);

        Label label = new Label(chapter.getTag());
        label.setStyle("-fx-font-size: 16px; -fx-font-family: 'Century';");

        Button readBtn = new Button("Read");
        readBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5;");
        readBtn.setOnAction(event -> System.out.println("Reading chapter: " + chapter.getTag()));

        // Edit button
        Button editBtn = new Button();
        editBtn.setStyle("-fx-background-color: transparent;");
        ImageView editIcon = new ImageView(new Image(getClass().getResourceAsStream("/icons/edit.png")));
        editIcon.setFitHeight(20);
        editIcon.setFitWidth(20);
        editBtn.setGraphic(editIcon);
        editBtn.setOnAction(event -> editChapter(chapter));

        // Delete button
        Button deleteBtn = new Button();
        deleteBtn.setStyle("-fx-background-color: transparent;");
        ImageView deleteIcon = new ImageView(new Image(getClass().getResourceAsStream("/icons/delete.png")));
        deleteIcon.setFitHeight(20);
        deleteIcon.setFitWidth(20);
        deleteBtn.setGraphic(deleteIcon);
        deleteBtn.setOnAction(event -> deleteChapter(chapter, chapterBox));

        HBox buttonBox = new HBox(10, editBtn, deleteBtn);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        chapterBox.getChildren().addAll(icon, label, readBtn, buttonBox);
        chapterContainer.getChildren().add(chapterBox);
        chapterBox.setOnMouseClicked(event -> openChapterDetails(chapter));

    }

    private void openChapterDetails(Chapter chapter) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ChapterDetails.fxml"));
            Parent chapterDetailsContent = loader.load();

            ChapterDetailsController controller = loader.getController();
            controller.setChapter(chapter);

            mainBorderPane.setCenter(chapterDetailsContent);

        } catch (IOException e) {
            System.err.println("Erreur lors du chargement du détail du chapitre : " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void editChapter(Chapter chapter) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddChapter.fxml"));
            Parent addChapterContent = loader.load();

            AddChapterController controller = loader.getController();
            controller.setMainBorderPane(mainBorderPane); // Si nécessaire
            controller.setChapterToEdit(chapter); // Passe le chapitre existant

            mainBorderPane.setCenter(addChapterContent);

        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de l'éditeur de chapitre : " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    void deleteChapter(Chapter chapter, HBox chapterBox) {
        try {
            chapterService.delete(chapter);
            chapterContainer.getChildren().remove(chapterBox);
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du chapitre : " + e.getMessage());
            e.printStackTrace();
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
            e.printStackTrace();
        }
    }




}
