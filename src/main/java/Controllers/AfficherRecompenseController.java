package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import models.Recompense;
import services.RecompenseServices;

public class AfficherRecompenseController {

    @FXML
    private ScrollPane recompenseListScrollPane;

    @FXML
    private VBox recompenseListVBox;

    @FXML
    private VBox recompensesVBox;

    private RecompenseServices recompenseServices = new RecompenseServices();

    @FXML
    public void initialize() {
        loadRecompenses();
    }

    private void loadRecompenses() {
        recompenseListVBox.getChildren().clear();

        for (Recompense recompense : recompenseServices.recupererTout()) {
            // Outer HBox for each recompense card
            HBox recompenseHBox = new HBox(20);
            recompenseHBox.setAlignment(Pos.CENTER_LEFT);
            recompenseHBox.setPrefHeight(131);
            recompenseHBox.setPrefWidth(704);
            recompenseHBox.setSpacing(20);
            recompenseHBox.setStyle("-fx-background-color: #f4f6f7; -fx-border-radius: 10px; -fx-padding: 15px; -fx-border-color: #bdc3c7; -fx-border-width: 1px;");

            // Left VBox with text content
            VBox texteVBox = new VBox(5);
            texteVBox.setPrefWidth(500);

            Label lblEnigme = new Label("Énigme: " + recompense.getEnigme().getDescription());
            lblEnigme.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            lblEnigme.setWrapText(true);

            Label lblType = new Label("Type: " + recompense.getTypeRecompense());
            lblType.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");
            lblType.setWrapText(true);

            Label lblDate = new Label("Date d'expiration: " + recompense.getDateExpiration());
            lblDate.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d;");
            lblDate.setWrapText(true);

            texteVBox.getChildren().addAll(lblEnigme, lblType, lblDate);

            // Right VBox with buttons (icons)
            VBox boutonsVBox = new VBox(10);
            boutonsVBox.setAlignment(Pos.CENTER_RIGHT);

            // Modifier button with icon
            Button btnModifier = new Button();
            btnModifier.setPrefHeight(34);
            btnModifier.setPrefWidth(37);
            btnModifier.setStyle("-fx-background-color: #0096c7; -fx-text-fill: white; -fx-font-weight: bold;");
            ImageView editIcon = new ImageView(new Image(getClass().getResource("/icon/edit-icon.png").toExternalForm()));
            editIcon.setFitHeight(32);
            editIcon.setFitWidth(26);
            editIcon.setPreserveRatio(true);
            btnModifier.setGraphic(editIcon);
            btnModifier.setOnAction(e -> modifierRecompense(recompense));

            // Supprimer button with icon
            Button btnSupprimer = new Button();
            btnSupprimer.setPrefHeight(28);
            btnSupprimer.setPrefWidth(40);
            btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
            ImageView deleteIcon = new ImageView(new Image(getClass().getResource("/icon/delete-icon.png").toExternalForm()));
            deleteIcon.setFitHeight(22);
            deleteIcon.setFitWidth(21);
            deleteIcon.setPreserveRatio(true);
            btnSupprimer.setGraphic(deleteIcon);
            btnSupprimer.setOnAction(e -> supprimerRecompense(recompense));

            boutonsVBox.getChildren().addAll(btnModifier, btnSupprimer);
            HBox.setMargin(boutonsVBox, new Insets(0, 0, 0, 90));

            // Combine into main HBox
            recompenseHBox.getChildren().addAll(texteVBox, boutonsVBox);

            // Add to VBox inside ScrollPane
            recompenseListVBox.getChildren().add(recompenseHBox);
        }
    }

    private void modifierRecompense(Recompense recompense) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ModifierRecompense.fxml"));
            Parent root = loader.load();

            ModifierRecompenseController controller = loader.getController();
            controller.initData(recompense);

            recompensesVBox.getScene().setRoot(root);
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la modification : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void supprimerRecompense(Recompense recompense) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText("Supprimer la récompense");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer cette récompense ? Cette action est irréversible.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    boolean success = recompenseServices.supprimer(recompense.getId());
                    if (success) {
                        showAlert("Succès", "Récompense supprimée avec succès.");
                        loadRecompenses(); // Recharger la liste après la suppression
                    } else {
                        showAlert("Erreur", "La suppression a échoué. Veuillez réessayer.");
                    }
                } catch (Exception e) {
                    showAlert("Erreur", "Erreur lors de la suppression : " + e.getMessage());
                    e.printStackTrace();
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

    @FXML
    public void naviguerAjouterRecompense(ActionEvent event) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/AjouterRecompense.fxml"));
        recompensesVBox.getScene().setRoot(root);
    }

    @FXML
    public void retourListeEnigmes(ActionEvent event) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/AfficherEnigme.fxml"));
        recompensesVBox.getScene().setRoot(root);
    }
} 