package com.example.demo.controllers;

import com.example.demo.models.Post;
import com.example.demo.models.Reply;
import com.example.demo.service.PostService;
import com.example.demo.service.RatingService;
import com.example.demo.service.ReplyService;
import com.example.demo.models.SwearWordFilter;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.HashMap;

public class PostDetailController {
    @FXML private Label titleLabel;
    @FXML private Label contentLabel;
    @FXML private Label dateLabel;
    @FXML private Label likesLabel;
    @FXML private Label dislikesLabel;
    @FXML private Label viewsLabel;
    @FXML private HBox ratingContainer;
    @FXML private Label ratingText;
    @FXML private ImageView imageView;
    @FXML private VBox repliesContainer;
    @FXML private TextArea replyTextArea;
    
    // Rating progress bars
    @FXML private ProgressBar rating5Bar;
    @FXML private ProgressBar rating4Bar;
    @FXML private ProgressBar rating3Bar;
    @FXML private ProgressBar rating2Bar;
    @FXML private ProgressBar rating1Bar;
    
    // Rating count labels
    @FXML private Label rating5Count;
    @FXML private Label rating4Count;
    @FXML private Label rating3Count;
    @FXML private Label rating2Count;
    @FXML private Label rating1Count;

    private final PostService postService = new PostService();
    private final ReplyService replyService = new ReplyService();
    private final RatingService ratingService = new RatingService();
    private final SwearWordFilter swearWordFilter = new SwearWordFilter();
    private Post currentPost;
    private int userRating = 0;
    private int currentUserId = 1;

    public void setPost(Post post) {
        this.currentPost = post;
        
        // Create rating table if it doesn't exist yet
        ratingService.createRatingTableIfNotExists();
        
        // Get user's previous rating for this post if any
        userRating = ratingService.getUserRatingForPost(post.getId(), currentUserId);
        
        updateUI();
        loadReplies();
        initializeStarRating();
        updateRatingDistribution();
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    private void updateUI() {
        titleLabel.setText(currentPost.getTitle());
        contentLabel.setText(currentPost.getContent());
        dateLabel.setText("Posted on " + currentPost.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy • HH:mm")));
        likesLabel.setText("👍 " + currentPost.getLikes());
        dislikesLabel.setText("👎 " + currentPost.getDislikes());
        viewsLabel.setText("👁️ " + currentPost.getViews() + " views");
        ratingText.setText(String.format("⭐ %.1f/5 (%d votes)", currentPost.getRating(), currentPost.getRatingCount()));

        if (currentPost.getImagePath() != null && !currentPost.getImagePath().isEmpty()) {
            try {
                Image image = new Image("file:" + currentPost.getImagePath());
                imageView.setImage(image);
                imageView.setVisible(true);
                imageView.setManaged(true);
                imageView.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");
            } catch (Exception e) {
                imageView.setVisible(false);
                imageView.setManaged(false);
            }
        } else {
            imageView.setVisible(false);
            imageView.setManaged(false);
        }
    }
    
    private void updateRatingDistribution() {
        // Get the rating distribution from the service
        Map<Integer, Integer> ratingDistribution = ratingService.getRatingDistribution(currentPost.getId());
        
        // Calculate total ratings
        int totalRatings = ratingDistribution.values().stream().mapToInt(Integer::intValue).sum();
        if (totalRatings == 0) totalRatings = 1; // Avoid division by zero
        
        // Update the progress bars and count labels
        updateRatingBar(rating5Bar, rating5Count, ratingDistribution.getOrDefault(5, 0), totalRatings);
        updateRatingBar(rating4Bar, rating4Count, ratingDistribution.getOrDefault(4, 0), totalRatings);
        updateRatingBar(rating3Bar, rating3Count, ratingDistribution.getOrDefault(3, 0), totalRatings);
        updateRatingBar(rating2Bar, rating2Count, ratingDistribution.getOrDefault(2, 0), totalRatings);
        updateRatingBar(rating1Bar, rating1Count, ratingDistribution.getOrDefault(1, 0), totalRatings);
    }
    
    private void updateRatingBar(ProgressBar bar, Label countLabel, int count, int total) {
        double percentage = (double) count / total;
        bar.setProgress(percentage);
        countLabel.setText(String.valueOf(count));
    }

    private void initializeStarRating() {
        ratingContainer.getChildren().clear();
        ratingContainer.getChildren().add(ratingText);

        for (int i = 1; i <= 5; i++) {
            Button star = new Button();
            star.setUserData(i);
            star.setStyle("-fx-background-color: transparent; -fx-padding: 2;");
            setStarAppearance(star, i <= userRating);

            star.setOnAction(event -> {
                int selectedRating = (int) star.getUserData();
                userRating = (userRating == selectedRating) ? 0 : selectedRating;
                updateStarsAppearance();
                submitRating();
            });

            ratingContainer.getChildren().add(star);
        }
    }

    private void updateStarsAppearance() {
        for (javafx.scene.Node node : ratingContainer.getChildren()) {
            if (node instanceof Button) {
                Button star = (Button) node;
                int starValue = (int) star.getUserData();
                setStarAppearance(star, starValue <= userRating);
            }
        }
    }

    private void setStarAppearance(Button star, boolean filled) {
        star.setText(filled ? "★" : "☆");
        star.setStyle(filled ?
                "-fx-text-fill: #f1c40f; -fx-font-size: 16px; -fx-background-color: transparent; -fx-padding: 2;" :
                "-fx-text-fill: #bdc3c7; -fx-font-size: 16px; -fx-background-color: transparent; -fx-padding: 2;");
    }

    private void submitRating() {
        if (userRating > 0 && ratingService.ratePost(currentPost.getId(), currentUserId, userRating)) {
            // Refresh the post data to get updated ratings
            currentPost = postService.getPostById(currentPost.getId());
            updateUI();
            updateRatingDistribution();
        }
    }

    private void loadReplies() {
        repliesContainer.getChildren().clear();
        var replies = replyService.getRepliesByPostId(currentPost.getId());

        if (replies.isEmpty()) {
            Label noRepliesLabel = new Label("No replies yet. Be the first to reply!");
            noRepliesLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #95a5a6; -fx-font-style: italic;");
            repliesContainer.getChildren().add(noRepliesLabel);
        } else {
            for (Reply reply : replies) {
                addReplyToUI(reply);
            }
        }
    }

    private void addReplyToUI(Reply reply) {
        VBox replyBox = new VBox(5);
        replyBox.setStyle("-fx-background-color: #f7f9fc; -fx-padding: 12; -fx-border-color: #e0e0e0; " +
                "-fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");

        HBox headerBox = new HBox(10);
        headerBox.setStyle("-fx-alignment: CENTER_LEFT;");

        Label authorLabel = new Label("Anonymous");
        authorLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        Label dateLabel = new Label("• " + reply.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        if (reply.getAuthorId() == currentUserId) {
            Button deleteButton = new Button("Delete");
            deleteButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-font-size: 11px; -fx-padding: 0 5;");
            deleteButton.setOnAction(e -> handleDeleteReply(reply));

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            headerBox.getChildren().addAll(authorLabel, dateLabel, spacer, deleteButton);
        } else {
            headerBox.getChildren().addAll(authorLabel, dateLabel);
        }

        Label contentLabel = new Label(reply.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-font-size: 13px;-fx-text-fill:black;");

        replyBox.getChildren().addAll(headerBox, contentLabel);
        repliesContainer.getChildren().add(replyBox);
    }

    private void handleDeleteReply(Reply reply) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Delete Reply");
        alert.setContentText("Are you sure you want to delete this reply?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (replyService.deleteReply(reply.getId())) {
                    loadReplies();
                    showAlert("Success", "Reply deleted successfully.");
                } else {
                    showAlert("Error", "Failed to delete reply. Please try again.");
                }
            }
        });
    }

    @FXML
    private void handleLike() {
        if (postService.likePost(currentPost.getId())) {
            currentPost.setLikes(currentPost.getLikes() + 1);
            updateUI();
        }
    }

    @FXML
    private void handleDislike() {
        if (postService.dislikePost(currentPost.getId())) {
            currentPost.setDislikes(currentPost.getDislikes() + 1);
            updateUI();
        }
    }

    @FXML
    private void handleReply() {
        replyTextArea.requestFocus();
    }

    @FXML
    private void handleSubmitReply() {
        String replyContent = replyTextArea.getText().trim();
        if (replyContent.isEmpty()) {
            showAlert("Warning", "Reply content cannot be empty.");
            return;
        }

        if (swearWordFilter.containsSwearWords(replyContent)) {
            showToxicContentAlert();
            return;
        }

        if (replyService.createReply(currentPost.getId(), replyContent, currentUserId)) {
            replyTextArea.clear();
            loadReplies();
            showAlert("Success", "Your reply has been posted.");
        } else {
            showAlert("Error", "Failed to submit reply. Please try again.");
        }
    }

    private void showToxicContentAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Inappropriate Content");
        alert.setHeaderText("Content Not Allowed");
        alert.setContentText("Your reply contains inappropriate language. Please remove any offensive words before posting.");

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2a2a2a;");
        dialogPane.lookup(".content.label").setStyle("-fx-text-fill: white;");
        dialogPane.lookup(".header-panel").setStyle("-fx-background-color: #121212;");
        dialogPane.lookup(".header-panel .label").setStyle("-fx-text-fill: #e50914;");

        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}