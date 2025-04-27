package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import models.Enigme;
import models.Recompense;
import services.EnigmeServices;
import services.RecompenseServices;

import java.time.LocalDate;

public class AjoutRecompenseController {

    @FXML private ComboBox<Enigme> cbEnigme;
    @FXML private TextField tfTypeRecompense;
    @FXML private DatePicker dpDateExpiration;

    private RecompenseServices recompenseService = new RecompenseServices();
    private EnigmeServices enigmeService = new EnigmeServices();

    @FXML
    public void initialize() {
        // Charger les énigmes dans le ComboBox
        cbEnigme.getItems().addAll(enigmeService.recupererTout());
        
        // Configurer l'affichage des énigmes dans le ComboBox
        cbEnigme.setCellFactory(lv -> new javafx.scene.control.ListCell<Enigme>() {
            @Override
            protected void updateItem(Enigme item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : "Énigme #" + item.getId() + " - " + item.getDescription());
            }
        });
        
        cbEnigme.setButtonCell(new javafx.scene.control.ListCell<Enigme>() {
            @Override
            protected void updateItem(Enigme item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : "Énigme #" + item.getId() + " - " + item.getDescription());
            }
        });
        
        // Ajouter un listener pour vérifier si l'énigme a déjà une récompense
        cbEnigme.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                if (recompenseService.enigmeADejaRecompense(newVal.getId())) {
                    showAlert("Attention", "L'énigme #" + newVal.getId() + " a déjà une récompense. Veuillez en choisir une autre.");
                    cbEnigme.setValue(oldVal);
                }
            }
        });
    }

    @FXML
    void ajouterRecompense(ActionEvent event) {
        try {
            Enigme enigme = cbEnigme.getValue();
            String typeRecompense = tfTypeRecompense.getText();
            LocalDate dateExpiration = dpDateExpiration.getValue();

            if (enigme == null || typeRecompense.isEmpty() || dateExpiration == null) {
                showAlert("Erreur", "Veuillez remplir tous les champs.");
                return;
            }

            // Vérifier si l'énigme a déjà une récompense
            if (recompenseService.enigmeADejaRecompense(enigme.getId())) {
                showAlert("Erreur", "L'énigme #" + enigme.getId() + " a déjà une récompense. Veuillez en choisir une autre.");
                return;
            }

            // Créer la récompense avec l'énigme sélectionnée
            Recompense r = new Recompense(enigme, typeRecompense, dateExpiration);
            recompenseService.ajouter(r);

            showAlert("Succès", "Récompense ajoutée avec succès pour l'énigme #" + enigme.getId() + " !");
            clearFields();

        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de l'ajout de la récompense : " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields() {
        cbEnigme.setValue(null);
        tfTypeRecompense.clear();
        dpDateExpiration.setValue(null);
    }

    @FXML
    void retourListeRecompenses(ActionEvent event) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/AfficherRecompense.fxml"));
        tfTypeRecompense.getScene().setRoot(root);
    }
} 