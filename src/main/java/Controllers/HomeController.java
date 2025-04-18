package Controllers;

import Controllers.templates.ImageUploaderController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Story;
import services.StoryService;

public class HomeController {

    @FXML
    private Button home;

    @FXML
    private TextField searchField;

    @FXML
    void SearchStory(ActionEvent event) {

    }
    @FXML
    private Button addStorybtn;

    @FXML
    void redirectToHome(ActionEvent event) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Home.fxml"));
        Parent root = loader.load();
       // searchField.getScene().setRoot(root);

    }

    @FXML
    void setActive(MouseEvent event) {

    }
    @FXML
    private FlowPane storyDisplay;
     // Matches fx:id in Home.fxml

    private final StoryService storyService = new StoryService(); // or inject if using DI

    @FXML
    public void initialize() {
        try {
            List<Story> stories = storyService.getAll(); // 👈 Call your existing method

            for (Story story : stories) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/StoryCard.fxml"));
                AnchorPane card = loader.load();

                StoryCardController controller = loader.getController();
                controller.setData(story);

                storyDisplay.getChildren().add(card);
            }

        } catch (SQLException e) {
            e.printStackTrace(); // Log or show an alert
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void redirectToAddStory(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddStory.fxml"));
            Parent addStoryView = loader.load();

            Scene scene = ((Node) event.getSource()).getScene();
            Stage stage = (Stage) scene.getWindow();
            stage.setScene(new Scene(addStoryView));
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

}
