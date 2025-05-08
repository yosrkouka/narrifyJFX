package Controllers;

import Controllers.APIs.MangaDexAuth;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;
import models.Bookmark;
import models.Chapter;
import models.Story;
import models.User;
import services.BookmarkService;
import services.HuggingFaceApiService;


import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;


public class ChapterDetailsController {

    @FXML private Text content;
    @FXML private Label tag;
    @FXML
    private Button bookmark;
    private User currentUser;
    private Chapter currentChapter;
    private Story currentStory;
    @FXML
    private ImageView imgProgress;
    private boolean isBookmarked = false;
    private BorderPane mainBorderPane;

    @FXML
    private ImageView chapterImg;
    private List<String> imageUrls; // Liste des images du chapitre
    private int currentPageIndex = 0;





    public void setChapter(Chapter chapter) {
        this.currentChapter = chapter;
        this.currentStory = chapter.getStory();
        this.currentUser = new User(4, "kouka", "kouk", "yosr@kouka.tn", "yosr", "marsa", "test.png", "97874357", "testest", "admin");; // For now
        tag.setText(chapter.getTag());
        content.setText(chapter.getContent());





        //bookmark
        BookmarkService bookmarkService = new BookmarkService();
        try {
            isBookmarked = bookmarkService.isBookmarked(currentUser.getId(), currentStory.getId(), Math.toIntExact(currentChapter.getId()));
            updateBookmarkImage();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateBookmarkImage() {
        String imagePath = isBookmarked ? "/icons/saved.png" : "/icons/unsaved.png";
        URL imageUrl = getClass().getResource(imagePath);

        if (imageUrl != null) {
            imgProgress.setImage(new Image(imageUrl.toExternalForm()));
        } else {
            System.err.println("❌ Image not found: " + imagePath);
        }
    }
    public void setOnlineChapter(Chapter chapter) {
        MangaDexAuth mangaDexAuth = new MangaDexAuth();
        imageUrls = mangaDexAuth.fetchChapterImageUrls(chapter.getOnlineId());
        currentPageIndex = 0;

        if (!imageUrls.isEmpty()) {
            updateImageView();
        } else {
            tag.setText("Aucune image à afficher.");
        }




    }



    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void saveProgress(ActionEvent event) {
        BookmarkService bookmarkService = new BookmarkService();

        try {
            if (isBookmarked) {
                bookmarkService.removeBookmark(currentUser.getId(), currentStory.getId(), Math.toIntExact(currentChapter.getId()));
                isBookmarked = false;
            } else {
                Bookmark bookmark = new Bookmark(currentUser.getId(), currentStory.getId(), Math.toIntExact(currentChapter.getId()));
                bookmarkService.saveBookmark(bookmark);
                isBookmarked = true;
            }
            updateBookmarkImage();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void generateEnding(ActionEvent event) {
        String previousChapterText = currentChapter.getContent();
       // System.out.println(previousChapterText);// assume you have this
        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return HuggingFaceApiService.generateEnding(previousChapterText);
            }
        };

        task.setOnSucceeded(e -> content.setText(task.getValue()));
        task.setOnFailed(e -> content.setText("Failed to generate ending."));

        new Thread(task).start();
    }
    @FXML
    private Button translate;
    @FXML



    public void setMainBorderPane(BorderPane mainBorderPane) {
        this.mainBorderPane = mainBorderPane;
    }
    @FXML
    private void handlePreviousPage() {
        if (imageUrls != null && currentPageIndex > 0) {
            currentPageIndex--;
            updateImageView();
        }
    }

    @FXML
    private void handleNextPage() {
        if (imageUrls != null && currentPageIndex < imageUrls.size() - 1) {
            currentPageIndex++;
            updateImageView();
        }
    }

    private void updateImageView() {
        String imageUrl = imageUrls.get(currentPageIndex);
        Image image = new Image(imageUrl, true);
        chapterImg.setImage(image);
        tag.setText("Page " + (currentPageIndex + 1) + "/" + imageUrls.size());
    }


}
