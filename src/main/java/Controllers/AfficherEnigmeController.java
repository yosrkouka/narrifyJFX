package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import models.Enigme;
import services.EnigmeServices;
import services.RecompenseServices;
import javafx.geometry.Pos;
import java.io.IOException;
import java.util.List;

public class AfficherEnigmeController {

    @FXML
    private ScrollPane enigmeListScrollPane;

    @FXML
    private VBox enigmeListVBox;

    @FXML
    private VBox enigmesVBox;  // VBox to hold all enigmes

    @FXML
    private TextField searchField;

    @FXML
    private Button previousButton;

    @FXML
    private Button nextButton;

    @FXML
    private Label pageLabel;

    private EnigmeServices enigmeServices = new EnigmeServices();
    private RecompenseServices recompenseServices = new RecompenseServices();
    
    private int currentPage = 1;
    private int itemsPerPage = 5;
    private List<Enigme> allEnigmes;
    private String currentSearchTerm = "";

    @FXML
    public void initialize() {
        loadEnigmes();
        setupSearchListener();
        setupPaginationButtons();
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            currentSearchTerm = newValue.toLowerCase();
            currentPage = 1;
            loadEnigmes();
        });
    }

    private void setupPaginationButtons() {
        previousButton.setOnAction(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadEnigmes();
            }
        });

        nextButton.setOnAction(e -> {
            int totalPages = (int) Math.ceil((double) getFilteredEnigmes().size() / itemsPerPage);
            if (currentPage < totalPages) {
                currentPage++;
                loadEnigmes();
            }
        });
    }

    private List<Enigme> getFilteredEnigmes() {
        if (currentSearchTerm.isEmpty()) {
            return enigmeServices.getAll();
        }
        return enigmeServices.getAll().stream()
                .filter(enigme -> enigme.getDescription().toLowerCase().contains(currentSearchTerm) ||
                        enigme.getReponseC().toLowerCase().contains(currentSearchTerm))
                .toList();
    }

    private void loadEnigmes() {
        enigmeListVBox.getChildren().clear();
        List<Enigme> filteredEnigmes = getFilteredEnigmes();
        
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, filteredEnigmes.size());
        
        int totalPages = (int) Math.ceil((double) filteredEnigmes.size() / itemsPerPage);
        pageLabel.setText("Page " + currentPage + " sur " + (totalPages == 0 ? 1 : totalPages));
        
        previousButton.setDisable(currentPage <= 1);
        nextButton.setDisable(currentPage >= totalPages || totalPages == 0);
        
        for (int i = startIndex; i < endIndex; i++) {
            Enigme enigme = filteredEnigmes.get(i);
            // Outer HBox for each enigme card
            HBox enigmaHBox = new HBox(20);
            enigmaHBox.setAlignment(Pos.CENTER_LEFT);
            enigmaHBox.setPrefHeight(131.0);
            enigmaHBox.setPrefWidth(704.0);
            enigmaHBox.setSpacing(20);
            enigmaHBox.setStyle("-fx-background-color: #ffffff; -fx-border-radius: 10px; -fx-padding: 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.1), 5, 0.0, 0, 5);");

            // Left VBox with text content
            VBox texteVBox = new VBox(10);
            texteVBox.setPrefWidth(500);

            Label lblDescription = new Label("Description: " + enigme.getDescription());
            lblDescription.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            lblDescription.setWrapText(true);

            Label lblReponse = new Label("Réponse: " + enigme.getReponseC());
            lblReponse.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");
            lblReponse.setWrapText(true);

            Label lblInfos = new Label("Difficulté: " + enigme.getDifficulte() + " | Points: " + enigme.getPoints() + " | Story ID: " + enigme.getStoryId());
            lblInfos.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d;");
            lblInfos.setWrapText(true);

            texteVBox.getChildren().addAll(lblDescription, lblReponse, lblInfos);

            // Right VBox with buttons
            VBox boutonsVBox = new VBox(10);
            boutonsVBox.setAlignment(Pos.CENTER_RIGHT);

            // Modifier button
            Button btnModifier = new Button("✏️");
            btnModifier.setPrefHeight(40.0);
            btnModifier.setPrefWidth(40.0);
            btnModifier.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px; -fx-background-radius: 5px;");
            btnModifier.setOnAction(e -> modifierEnigme(enigme));

            // Supprimer button
            Button btnSupprimer = new Button("🗑️");
            btnSupprimer.setPrefHeight(40.0);
            btnSupprimer.setPrefWidth(40.0);
            btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px; -fx-background-radius: 5px;");
            btnSupprimer.setOnAction(e -> supprimerEnigme(enigme));

            // Récompense button
            Button btnRecompense = new Button("🎁");
            btnRecompense.setPrefHeight(40.0);
            btnRecompense.setPrefWidth(40.0);
            btnRecompense.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px; -fx-background-radius: 5px;");
            btnRecompense.setOnAction(e -> afficherRecompense(enigme));

            boutonsVBox.getChildren().addAll(btnModifier, btnSupprimer, btnRecompense);
            HBox.setMargin(boutonsVBox, new Insets(0, 0, 0, 90));

            enigmaHBox.getChildren().addAll(texteVBox, boutonsVBox);
            enigmeListVBox.getChildren().add(enigmaHBox);
        }
    }

    private void afficherRecompense(Enigme enigme) {
        try {
            // Vérifier si l'énigme a une récompense
            if (recompenseServices.enigmeADejaRecompense(enigme.getId())) {
                // Charger la vue des récompenses
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/AfficherRecompense.fxml"));
                Parent root = loader.load();
                enigmesVBox.getScene().setRoot(root);
            } else {
                showAlert("Information", "Cette énigme n'a pas encore de récompense.");
            }
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de l'affichage des récompenses : " + e.getMessage());
        }
    }

    // Modify the selected Enigme
    private void modifierEnigme(Enigme enigme) {
        try {
            // Pass the selected Enigme to the modifier screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ModifierEnigme.fxml"));
            Parent root = loader.load();

            ModifierEnigmeController controller = loader.getController();
            controller.initData(enigme);

            // Show the modifier scene
            enigmesVBox.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Delete the selected Enigme
    private void supprimerEnigme(Enigme enigme) {
        try {
            enigmeServices.delete(enigme);
            showAlert("Succès", "Énigme supprimée avec succès.");

            // Refresh the list
            loadEnigmes();
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la suppression.");
        }
    }

    // Display alert messages
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void naviguerAjouterEnigme(ActionEvent event) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/AjouterEnigme.fxml"));
        enigmesVBox.getScene().setRoot(root);
    }

    @FXML
    void naviguerAfficherRecompense(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/AfficherRecompense.fxml"));
            enigmesVBox.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
