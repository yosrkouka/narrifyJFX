package com.example.demo.utils;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

public class NotificationUtil {
    private static final Duration SHOW_DURATION = Duration.seconds(3);

    public static void showNotification(String message, String type, Window owner) {
        HBox content = createContent(message, type);
        Stage stage = createStage(content, owner);
        setupAnimations(content, stage);
    }

    private static HBox createContent(String message, String type) {
        Label label = new Label(message);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        HBox box = new HBox(10, label);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(15, 20, 15, 20));
        box.setStyle(getStyle(type) + "-fx-background-radius: 10;");
        box.setEffect(new DropShadow(10, Color.gray(0, 0.5)));

        return box;
    }

    private static Stage createStage(HBox content, Window owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initStyle(StageStyle.TRANSPARENT);

        StackPane root = new StackPane(content);
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);

        // Position bottom right relative to owner window
        stage.setX(owner.getX() + owner.getWidth() - 350);
        stage.setY(owner.getY() + owner.getHeight() - 100);

        stage.show();
        return stage;
    }

    private static void setupAnimations(HBox content, Stage stage) {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), content);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition pause = new PauseTransition(SHOW_DURATION);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), content);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        SequentialTransition sequence = new SequentialTransition(fadeIn, pause, fadeOut);
        sequence.setOnFinished(e -> stage.close());
        sequence.play();
    }

    private static String getStyle(String type) {
        return switch(type.toLowerCase()) {
            case "success" -> "-fx-background-color: linear-gradient(to right, #4CAF50, #8BC34A);";
            case "error" -> "-fx-background-color: linear-gradient(to right, #F44336, #FF5252);";
            case "warning" -> "-fx-background-color: linear-gradient(to right, #FF9800, #FFC107);";
            default -> "-fx-background-color: linear-gradient(to right, #2196F3, #03A9F4);";
        };
    }
} 