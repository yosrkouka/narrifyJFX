package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import models.Enigme;
import services.EnigmeServices;

public class ModifierEnigmeController {

    @FXML
    private TextField tfDescription, tfReponseC, tfDifficulte, tfPoints, tfStoryId;

    private Enigme enigme;

    public void initData(Enigme e) {
        this.enigme = e;
        tfDescription.setText(e.getDescription());
        tfReponseC.setText(e.getReponseC());
        tfDifficulte.setText(e.getDifficulte());
        tfPoints.setText(String.valueOf(e.getPoints()));
        tfStoryId.setText(String.valueOf(e.getStoryId()));
    }

    @FXML
    void validerModification(ActionEvent event) {
        try {
            enigme.setDescription(tfDescription.getText());
            enigme.setReponseC(tfReponseC.getText());
            enigme.setDifficulte(tfDifficulte.getText());
            enigme.setPoints(Integer.parseInt(tfPoints.getText()));
            enigme.setStoryId(Integer.parseInt(tfStoryId.getText()));

            new EnigmeServices().modifier(enigme);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Modification enregistrée !");
            alert.show();

            // Retour à la page précédente
            Parent root = FXMLLoader.load(getClass().getResource("/AfficherEnigme.fxml"));
            tfDescription.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
