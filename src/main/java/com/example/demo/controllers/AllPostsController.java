package com.example.demo.controllers;

import com.example.demo.models.Post;
import com.example.demo.service.PostService;
import com.example.demo.utils.NotificationUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AllPostsController {
    @FXML private TextField searchField;
    @FXML private Button addPostButton;
    @FXML private Button topRatedButton;
    @FXML private Pagination pagination;

    private final PostService postService = new PostService();
    private static final int POSTS_PER_PAGE = 6;
    private List<Post> allPosts = new ArrayList<>();

    @FXML
    public void initialize() {
        loadPosts();
        searchField.textProperty().addListener((observable, oldValue, newValue) -> handleSearch(newValue));
        addPostButton.setOnAction(e -> openAddPostDialog());
        topRatedButton.setOnAction(e -> loadTopRatedPosts());

        // Apply CSS styles programmatically
        applyStyles();
    }

    private void applyStyles() {
        // Set styles for the root container
        pagination.setStyle("-fx-background-color: #121212;");
        searchField.setStyle("-fx-background-color: #2a2a2a; -fx-text-fill: white; -fx-prompt-text-fill: #8f8f8f; -fx-border-color: #e50914; -fx-border-radius: 3;");
        addPostButton.setStyle("-fx-background-color: #e50914; -fx-text-fill: white; -fx-border-radius: 3;");
        topRatedButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-border-radius: 3;");
    }

    private void loadTopRatedPosts() {
        allPosts = postService.getTopRatedPosts();
        updatePagination();
        showAlert("Top Rated", "Showing posts sorted by popularity (likes and rating)");
    }

    private void loadPosts() {
        allPosts = postService.getAllPosts();
        updatePagination();
    }

    private void handleSearch(String term) {
        allPosts = term.isEmpty() ? postService.getAllPosts() : postService.searchPosts(term);
        updatePagination();
    }

    private void updatePagination() {
        int pageCount = (int) Math.ceil((double) allPosts.size() / POSTS_PER_PAGE);
        pagination.setPageCount(pageCount > 0 ? pageCount : 1);
        pagination.setCurrentPageIndex(0);
        pagination.setPageFactory(this::createPage);
    }

    private VBox createPage(int pageIndex) {
        FlowPane postsContainer = new FlowPane();
        postsContainer.setHgap(20);
        postsContainer.setVgap(20);
        postsContainer.setPadding(new javafx.geometry.Insets(10));
        postsContainer.setPrefWrapLength(800);

        int start = pageIndex * POSTS_PER_PAGE;
        int end = Math.min(start + POSTS_PER_PAGE, allPosts.size());
        List<Post> pagePosts = allPosts.subList(start, end);

        for (Post post : pagePosts) {
            postsContainer.getChildren().add(createPostCard(post));
        }

        VBox pageLayout = new VBox(postsContainer);
        pageLayout.setSpacing(10);
        pageLayout.setFillWidth(true);
        return pageLayout;
    }

    private VBox createPostCard(Post post) {
        VBox card = new VBox();
        card.setPrefWidth(300);
        card.setStyle("-fx-background-color: #1a1a1a; -fx-border-color: #e50914; -fx-border-width: 1; -fx-border-radius: 5;");
        card.setSpacing(10);
        card.setPadding(new javafx.geometry.Insets(10));

        // Image for the post cover
        ImageView postImageView = new ImageView();
        if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
            try {
                Image image = new Image("file:" + post.getImagePath());
                postImageView.setImage(image);
                postImageView.setFitWidth(300);
                postImageView.setFitHeight(200);
                postImageView.setPreserveRatio(true);
                postImageView.setSmooth(true);
            } catch (Exception e) {
                postImageView.setVisible(false);
            }
        } else {
            postImageView.setVisible(false);
        }

        card.getChildren().add(postImageView);

        // Popular badge
        if (post.getLikes() > 50 || post.getRating() > 4.0) {
            HBox popularityBox = new HBox(5);
            Label popularLabel = new Label("🔥 POPULAR");
            popularLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #f39c12;");
            popularityBox.getChildren().add(popularLabel);
            card.getChildren().add(popularityBox);
        }

        Label titleLabel = new Label(post.getTitle());
        titleLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");

        Label contentLabel = new Label(limitContent(post.getContent(), 75));
        contentLabel.setStyle("-fx-text-fill: lightgray;");
        contentLabel.setWrapText(true);

        // Stats section
        HBox statsBox = new HBox(10);
        Label likesLabel = new Label("👍 " + post.getLikes());
        likesLabel.setStyle("-fx-text-fill: #27ae60;");
        Label viewsLabel = new Label("👁️ " + post.getViews());
        viewsLabel.setStyle("-fx-text-fill: #3498db;");
        Label ratingLabel = new Label("⭐ " + String.format("%.1f", post.getRating()));
        ratingLabel.setStyle("-fx-text-fill: #f39c12;");
        statsBox.getChildren().addAll(likesLabel, viewsLabel, ratingLabel);

        Label dateLabel = new Label(post.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        dateLabel.setStyle("-fx-text-fill: lightgray;");

        // Action buttons
        HBox buttonContainer = new HBox(10);
        Button editButton = new Button("Edit");
        editButton.setStyle("-fx-background-color: #e50914; -fx-text-fill: white;");
        editButton.setOnAction(e -> openEditPostDialog(post));

        Button showButton = new Button("Show");
        showButton.setStyle("-fx-background-color: #2a2a2a; -fx-text-fill: white;");
        showButton.setOnAction(e -> openShowPostDialog(post));

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-background-color: #e50914; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> handleDeletePost(post));

        buttonContainer.getChildren().addAll(editButton, showButton, deleteButton);
        card.getChildren().addAll(titleLabel, contentLabel, statsBox, dateLabel, buttonContainer);

        return card;
    }

    private String limitContent(String content, int maxLength) {
        return content.length() <= maxLength ? content : content.substring(0, maxLength) + "...";
    }

    private void openAddPostDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo/views/add-post.fxml"));
            VBox addPostRoot = loader.load();
            Stage addPostStage = new Stage();
            addPostStage.initModality(Modality.APPLICATION_MODAL);
            addPostStage.setTitle("Add New Post");
            addPostStage.setScene(new Scene(addPostRoot));
            addPostStage.showAndWait();
            loadPosts();
        } catch (IOException e) {
            showAlert("Error", "Failed to open the Add Post dialog.");
        }
    }

    private void openEditPostDialog(Post post) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo/views/post_edit.fxml"));
            VBox editPostRoot = loader.load();

            PostEditController controller = loader.getController();
            controller.setPost(post, this::loadPosts);

            Stage editPostStage = new Stage();
            editPostStage.initModality(Modality.APPLICATION_MODAL);
            editPostStage.setTitle("Edit Post");
            editPostStage.setScene(new Scene(editPostRoot));
            editPostStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to open the Edit Post dialog.");
        }
    }

    private void openShowPostDialog(Post post) {
        try {
            // Increment views when showing post
            postService.incrementPostViews(post.getId());
            post.setViews(post.getViews() + 1);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demo/views/post_detail.fxml"));
            VBox showPostRoot = loader.load();

            PostDetailController controller = loader.getController();
            controller.setPost(post);

            Stage showPostStage = new Stage();
            showPostStage.initModality(Modality.APPLICATION_MODAL);
            showPostStage.setTitle("Post Details");
            showPostStage.setScene(new Scene(showPostRoot));
            showPostStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to open the Show Post dialog.");
        }
    }

    private void handleDeletePost(Post post) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Deletion");
        confirmDialog.setHeaderText("Are you sure you want to delete this post?");
        confirmDialog.setContentText(post.getTitle());
        confirmDialog.getDialogPane().setStyle("-fx-background-color: #1a1a1a;");

        Button okButton = (Button) confirmDialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setStyle("-fx-background-color: #e50914; -fx-text-fill: white;");

        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (postService.deletePost(post.getId())) {
                    // Pass the current window as third parameter
                    NotificationUtil.showNotification(
                            "Post deleted successfully! ",
                            "success",
                            addPostButton.getScene().getWindow() // This gets the current window
                    );
                    loadPosts();
                } else {
                    NotificationUtil.showNotification(
                            "Failed to delete post! ❌",
                            "error",
                            addPostButton.getScene().getWindow()
                    );
                }
            }
        });
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}