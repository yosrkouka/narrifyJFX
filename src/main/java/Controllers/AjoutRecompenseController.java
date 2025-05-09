package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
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

    @FXML private Label errorEnigme;
    @FXML private Label errorType;
    @FXML private Label errorDate;

    private RecompenseServices recompenseService = new RecompenseServices();
    private EnigmeServices enigmeService = new EnigmeServices();

    @FXML
    public void initialize() {
        cbEnigme.getItems().addAll(enigmeService.getAll());

        cbEnigme.setCellFactory(lv -> new ListCell<Enigme>() {
            @Override
            protected void updateItem(Enigme item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : "Énigme #" + item.getId() + " - " + item.getDescription());
            }
        });

        cbEnigme.setButtonCell(new ListCell<Enigme>() {
            @Override
            protected void updateItem(Enigme item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : "Énigme #" + item.getId() + " - " + item.getDescription());
            }
        });

        cbEnigme.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && recompenseService.enigmeADejaRecompense(newVal.getId())) {
                showAlert("Attention", "L'énigme #" + newVal.getId() + " a déjà une récompense. Veuillez en choisir une autre.");
                cbEnigme.setValue(oldVal);
            }
        });
    }

    @FXML
    void ajouterRecompense(ActionEvent event) {
        clearErrorLabels();

        Enigme enigme = cbEnigme.getValue();
        String typeRecompense = tfTypeRecompense.getText().trim();
        LocalDate dateExpiration = dpDateExpiration.getValue();

        boolean valid = true;

        if (enigme == null) {
            errorEnigme.setText("Veuillez sélectionner une énigme.");
            valid = false;
        }

        if (typeRecompense.isEmpty()) {
            errorType.setText("Veuillez saisir un type de récompense.");
            valid = false;
        }

        if (dateExpiration == null) {
            errorDate.setText("Veuillez sélectionner une date.");
            valid = false;
        } else if (!dateExpiration.isAfter(LocalDate.now())) {
            errorDate.setText("La date doit être postérieure à aujourd'hui.");
            valid = false;
        }

        if (!valid) return;

        // Double vérification pour la récompense
        if (recompenseService.enigmeADejaRecompense(enigme.getId())) {
            showAlert("Erreur", "L'énigme #" + enigme.getId() + " a déjà une récompense.");
            return;
        }

        Recompense r = new Recompense(enigme, typeRecompense, dateExpiration);
        try {
            recompenseService.create(r);
            showAlert("Succès", "Récompense ajoutée avec succès pour l'énigme #" + enigme.getId() + " !");
            clearFields();
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de l'ajout de la récompense : " + e.getMessage());
        }
    }

    private void clearErrorLabels() {
        errorEnigme.setText("");
        errorType.setText("");
        errorDate.setText("");
    }

    private void clearFields() {
        cbEnigme.setValue(null);
        tfTypeRecompense.clear();
        dpDateExpiration.setValue(null);
        clearErrorLabels();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void retourListeRecompenses(ActionEvent event) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/AfficherRecompense.fxml"));
        tfTypeRecompense.getScene().setRoot(root);
    }
}
