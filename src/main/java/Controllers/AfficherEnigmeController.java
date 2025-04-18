package Controllers;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import models.Enigme;
import services.EnigmeServices;

import java.io.IOException;
import java.util.List;

import static services.EnigmeServices.*;

public class AfficherEnigmeController {

    @FXML
    private TableColumn<?, ?> colDescription;

    @FXML
    private TableColumn<?, ?> colDifficulte;

    @FXML
    private TableColumn<?, ?> colId;

    @FXML
    private TableColumn<?, ?> colPoints;

    @FXML
    private TableColumn<?, ?> colStoryId;

    @FXML
    private TableView<Enigme> tableEnigmes;

    @FXML
    private TableColumn<?,?> colReponseC;

    private ObservableList<Enigme> enigmesList = FXCollections.observableArrayList();





    @FXML
    public void initialize() {
        EnigmeServices es = new EnigmeServices();
        ObservableList<Enigme> ob = FXCollections.observableList(es.recupererTout());
        tableEnigmes.setItems(ob);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDifficulte.setCellValueFactory(new PropertyValueFactory<>("difficulte"));
        colPoints.setCellValueFactory(new PropertyValueFactory<>("points"));
        colStoryId.setCellValueFactory(new PropertyValueFactory<>("storyId"));
        colReponseC.setCellValueFactory(new PropertyValueFactory<>("reponseC"));

    }

    public void ajouterEnigme(ActionEvent actionEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/AjouterEnigme.fxml"));
        Parent root = loader.load();
        tableEnigmes.getScene().setRoot(root); // ou n’importe quel élément du FXML pour accéder à la scene
    }

    public void supprimerEnigme(ActionEvent actionEvent) {
        Enigme selected = tableEnigmes.getSelectionModel().getSelectedItem();
        if (selected != null) {
            EnigmeServices service = new EnigmeServices();
            service.supprimer(selected.getId());
            tableEnigmes.getItems().remove(selected);
            showAlert("Succès", "Énigme supprimée !");
        } else {
            showAlert("Erreur", "Veuillez sélectionner une énigme à supprimer.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void modifierEnigme(ActionEvent event) throws IOException {
        Enigme selected = tableEnigmes.getSelectionModel().getSelectedItem();

        if (selected != null) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ModifierEnigme.fxml"));
            Parent root = loader.load();

            ModifierEnigmeController controller = loader.getController();
            controller.initData(selected);

            tableEnigmes.getScene().setRoot(root);
        } else {
            System.out.println("Veuillez sélectionner une énigme à modifier.");
        }
    }
}