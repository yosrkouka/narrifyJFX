package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

public class basefrontController {
    
    @FXML
    private Button homeBtn;
    
    @FXML
    private Button eventBtn;
    
    @FXML
    private Button userBtn;
    
    @FXML
    private Button gallerieBtn;
    
    @FXML
    private Button backOfficeBtn;
    
    @FXML
    private StackPane contentArea;
    
    @FXML
    public void initialize() {
        // Set the home button as active by default
        homeBtn.getStyleClass().add("active");
        // Load home content by default
        navigateToHome(null);
    }
    
    @FXML
    public void navigateToHome(ActionEvent event) {
        resetButtonStyles();
        homeBtn.getStyleClass().add("active");
        // Code to load home content will go here
        System.out.println("Navigated to Home");
    }
    
    @FXML
    public void navigateToEvents(ActionEvent event) {
        resetButtonStyles();
        eventBtn.getStyleClass().add("active");
        
        try {
            Parent eventView = FXMLLoader.load(getClass().getResource("/event/listevent.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(eventView);
            System.out.println("Navigated to Events");
        } catch (IOException e) {
            System.err.println("Error loading events page: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    public void navigateToUsers(ActionEvent event) {
        resetButtonStyles();
        userBtn.getStyleClass().add("active");
        // Code to load users content will go here
        System.out.println("Navigated to Users");
    }
    
    @FXML
    public void navigateToGallery(ActionEvent event) {
        resetButtonStyles();
        gallerieBtn.getStyleClass().add("active");
        // Code to load gallery content will go here
        System.out.println("Navigated to Gallery");
    }
    
    @FXML
    public void navigateToBackOffice(ActionEvent event) {
        resetButtonStyles();
        backOfficeBtn.getStyleClass().add("active");
        
        try {
            Parent backOfficeView = FXMLLoader.load(getClass().getResource("/backoffice/dashboard.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(backOfficeView);
            System.out.println("Navigated to BackOffice");
        } catch (IOException e) {
            System.err.println("Error loading backoffice page: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void resetButtonStyles() {
        homeBtn.getStyleClass().remove("active");
        eventBtn.getStyleClass().remove("active");
        userBtn.getStyleClass().remove("active");
        gallerieBtn.getStyleClass().remove("active");
        backOfficeBtn.getStyleClass().remove("active");
    }
}
