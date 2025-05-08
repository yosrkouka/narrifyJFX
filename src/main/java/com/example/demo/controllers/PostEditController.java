package com.example.demo.controllers;

import com.example.demo.models.Post;
import com.example.demo.service.PostService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDateTime;

public class PostEditController {
    @FXML private TextField titleField;
    @FXML private TextArea contentArea;
    @FXML private Label imagePathLabel;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Button browseButton;

    private PostService postService = new PostService();
    private Post currentPost;
    private Runnable refreshCallback;
    private String imagePath;

    public void setPost(Post post, Runnable refreshCallback) {
        this.currentPost = post;
        this.refreshCallback = refreshCallback;

        titleField.setText(post.getTitle());
        contentArea.setText(post.getContent());
        imagePathLabel.setText(post.getImagePath());
        this.imagePath = post.getImagePath();
    }

    @FXML
    private void initialize() {
        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> cancelButton.getScene().getWindow().hide());
        browseButton.setOnAction(e -> handleBrowse());
    }

    private void handleSave() {
        currentPost.setTitle(titleField.getText());
        currentPost.setContent(contentArea.getText());
        currentPost.setImagePath(imagePath);

        if (postService.updatePost(currentPost)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Post updated successfully!");
            alert.showAndWait();
            refreshCallback.run();
            saveButton.getScene().getWindow().hide();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to update post!");
            alert.showAndWait();
        }
    }

    private void handleBrowse() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File file = fileChooser.showOpenDialog(browseButton.getScene().getWindow());
        if (file != null) {
            imagePath = file.getAbsolutePath();
            imagePathLabel.setText(file.getName());
        }
    }
}


