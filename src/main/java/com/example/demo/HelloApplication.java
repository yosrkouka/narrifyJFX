package com.example.demo;

import com.example.demo.service.RatingService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Initialize the ratings table
        initializeDatabase();
        
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("views/add-post.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    private void initializeDatabase() {
        // Create the rating table if it doesn't exist
        RatingService ratingService = new RatingService();
        ratingService.createRatingTableIfNotExists();
    }

    public static void main(String[] args) {
        launch();
    }
}