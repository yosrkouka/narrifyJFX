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

public class ModifierRecompenseController {

    @FXML
    private ComboBox<Enigme> cbEnigme;
    @FXML
    private TextField tfTypeRecompense;
    @FXML
    private DatePicker dpDateExpiration;

    private Recompense recompense;
    private RecompenseServices recompenseService = new RecompenseServices();
    private EnigmeServices enigmeService = new EnigmeServices();

    public void initData(Recompense r) {
        this.recompense = r;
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
        
        // Pré-remplir les champs
        cbEnigme.setValue(r.getEnigme());
        tfTypeRecompense.setText(r.getTypeRecompense());
        dpDateExpiration.setValue(r.getDateExpiration());
        
        // Ajouter un listener pour vérifier si l'énigme a déjà une récompense (autre que celle qu'on modifie)
        cbEnigme.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                if (recompenseService.enigmeADejaRecompense(newVal.getId(), r.getId())) {
                    showAlert("Attention", "L'énigme #" + newVal.getId() + " a déjà une récompense. Veuillez en choisir une autre.");
                    cbEnigme.setValue(oldVal);
                }
            }
        });
    }

    @FXML
    void validerModification(ActionEvent event) {
        try {
            Enigme enigme = cbEnigme.getValue();
            String typeRecompense = tfTypeRecompense.getText();
            LocalDate dateExpiration = dpDateExpiration.getValue();

            if (enigme == null || typeRecompense.isEmpty() || dateExpiration == null) {
                showAlert("Erreur", "Veuillez remplir tous les champs.");
                return;
            }

            // Vérifier si l'énigme a déjà une récompense (autre que celle qu'on modifie)
            if (recompenseService.enigmeADejaRecompense(enigme.getId(), recompense.getId())) {
                showAlert("Erreur", "L'énigme #" + enigme.getId() + " a déjà une récompense. Veuillez en choisir une autre.");
                return;
            }

            recompense.setEnigme(enigme);
            recompense.setTypeRecompense(typeRecompense);
            recompense.setDateExpiration(dateExpiration);

            recompenseService.modifier(recompense);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Modification enregistrée !");
            alert.show();

            // Retour à la page précédente
            Parent root = FXMLLoader.load(getClass().getResource("/AfficherRecompense.fxml"));
            tfTypeRecompense.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
} 