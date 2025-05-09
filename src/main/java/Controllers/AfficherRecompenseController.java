package Controllers;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import models.Recompense;
import services.RecompenseServices;
import services.RecompensePDFService;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class AfficherRecompenseController implements Initializable {

    @FXML
    private VBox recompensesVBox;
    @FXML
    private VBox recompenseListVBox;
    @FXML
    private ScrollPane recompenseListScrollPane;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> filterComboBox;
    @FXML
    private Pagination pagination;
    @FXML
    private Button printButton;

    private final RecompenseServices recompenseServices = new RecompenseServices();
    private final RecompensePDFService pdfService = new RecompensePDFService();
    private List<Recompense> allRecompenses = new ArrayList<>();
    private List<Recompense> filteredRecompenses = new ArrayList<>();
    private static final int ITEMS_PER_PAGE = 5;
    private Image editIconImage;
    private Image deleteIconImage;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            loadIcons();
            setupUI();
            loadData();
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de l'initialisation : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadIcons() {
        try {
            URL editIconUrl = getClass().getResource("/icon/edit-icon.png");
            URL deleteIconUrl = getClass().getResource("/icon/delete-icon.png");
            if (editIconUrl != null) {
                editIconImage = new Image(editIconUrl.toExternalForm());
            }
            if (deleteIconUrl != null) {
                deleteIconImage = new Image(deleteIconUrl.toExternalForm());
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement des icônes : " + e.getMessage());
        }
    }

    private void setupUI() {
        // Configure filter ComboBox
        filterComboBox.getItems().addAll("All", "Valid", "Expired");
        filterComboBox.setValue("All");

        // Configure search listener with debouncing
        ChangeListener<String> searchListener = (obs, old, newValue) -> refreshDisplay();
        searchField.textProperty().addListener((obs, old, newValue) -> {
            searchField.textProperty().removeListener(searchListener);
            Platform.runLater(() -> {
                searchField.textProperty().addListener(searchListener);
                refreshDisplay();
            });
        });

        // Configure filter listener
        filterComboBox.valueProperty().addListener((obs, old, newValue) -> refreshDisplay());

        // Configure pagination
        pagination.setPageFactory(pageIndex -> {
            updatePage(pageIndex);
            return recompenseListVBox;
        });

        // Configure print button
        printButton.setOnAction(event -> generatePDF());
    }

    private void loadData() {
        try {
            allRecompenses = recompenseServices.getAll();
            filteredRecompenses = new ArrayList<>(allRecompenses);
            updatePagination();
            updatePage(0); // Display first page
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors du chargement des données : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void refreshDisplay() {
        try {
            filterAndSearchData();
            updatePagination();
            updatePage(pagination.getCurrentPageIndex());
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la mise à jour de l'affichage : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void filterAndSearchData() {
        String searchText = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
        String filterType = filterComboBox.getValue() != null ? filterComboBox.getValue() : "All";

        filteredRecompenses = allRecompenses.stream()
                .filter(recompense -> {
                    // Sequential search across fields
                    boolean matchesSearch = searchText.isEmpty() ||
                            (recompense.getTypeRecompense() != null && recompense.getTypeRecompense().toLowerCase().contains(searchText)) ||
                            (recompense.getDateExpiration() != null && recompense.getDateExpiration().toString().toLowerCase().contains(searchText)) ||
                            (recompense.getEnigme() != null && String.valueOf(recompense.getEnigme().getId()).contains(searchText));

                    // Expiration-based filtering
                    boolean matchesFilter;
                    LocalDate today = LocalDate.now();
                    switch (filterType) {
                        case "Valid":
                            matchesFilter = recompense.getDateExpiration() == null || !recompense.getDateExpiration().isBefore(today);
                            break;
                        case "Expired":
                            matchesFilter = recompense.getDateExpiration() != null && recompense.getDateExpiration().isBefore(today);
                            break;
                        default: // "All"
                            matchesFilter = true;
                    }

                    return matchesSearch && matchesFilter;
                })
                .collect(Collectors.toList());
    }

    private void updatePagination() {
        int totalItems = filteredRecompenses.size();
        int pageCount = (totalItems + ITEMS_PER_PAGE - 1) / ITEMS_PER_PAGE;
        pagination.setPageCount(Math.max(1, pageCount));
    }

    private void updatePage(int pageIndex) {
        recompenseListVBox.getChildren().clear();
        int fromIndex = pageIndex * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredRecompenses.size());

        for (int i = fromIndex; i < toIndex; i++) {
            Recompense recompense = filteredRecompenses.get(i);
            HBox recompenseHBox = createRecompenseCard(recompense);
            recompenseListVBox.getChildren().add(recompenseHBox);
        }
    }

    private HBox createRecompenseCard(Recompense recompense) {
        HBox recompenseHBox = new HBox(20);
        recompenseHBox.setAlignment(Pos.CENTER_LEFT);
        recompenseHBox.setPrefHeight(131);
        recompenseHBox.setPrefWidth(704);
        recompenseHBox.setStyle("-fx-background-color: #f4f6f7; -fx-border-radius: 10px; -fx-padding: 15px; -fx-border-color: #bdc3c7; -fx-border-width: 1px;");

        VBox texteVBox = new VBox(5);
        texteVBox.setPrefWidth(500);

        if (recompense.getEnigme() != null) {
            Label lblEnigmeId = new Label("ID Énigme: " + recompense.getEnigme().getId());
            lblEnigmeId.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            lblEnigmeId.setWrapText(true);

            Label lblEnigmeDesc = new Label("Description: " + (recompense.getEnigme().getDescription() != null ? recompense.getEnigme().getDescription() : "N/A"));
            lblEnigmeDesc.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");
            lblEnigmeDesc.setWrapText(true);

            texteVBox.getChildren().addAll(lblEnigmeId, lblEnigmeDesc);
        } else {
            Label lblError = new Label("Énigme non trouvée");
            lblError.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
            texteVBox.getChildren().add(lblError);
        }

        Label lblType = new Label("Type: " + (recompense.getTypeRecompense() != null ? recompense.getTypeRecompense() : "N/A"));
        lblType.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");
        lblType.setWrapText(true);

        Label lblDate = new Label("Date d'expiration: " + (recompense.getDateExpiration() != null ? recompense.getDateExpiration() : "N/A"));
        lblDate.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d;");
        lblDate.setWrapText(true);

        texteVBox.getChildren().addAll(lblType, lblDate);

        VBox boutonsVBox = new VBox(10);
        boutonsVBox.setAlignment(Pos.CENTER_RIGHT);

        Button btnModifier = new Button();
        btnModifier.setPrefHeight(34);
        btnModifier.setPrefWidth(37);
        btnModifier.setStyle("-fx-background-color: #0096c7; -fx-text-fill: white; -fx-font-weight: bold;");

        if (editIconImage != null) {
            ImageView editIcon = new ImageView(editIconImage);
            editIcon.setFitHeight(32);
            editIcon.setFitWidth(26);
            editIcon.setPreserveRatio(true);
            btnModifier.setGraphic(editIcon);
        } else {
            btnModifier.setText("✏");
        }

        btnModifier.setOnAction(e -> modifierRecompense(recompense));

        Button btnSupprimer = new Button();
        btnSupprimer.setPrefHeight(28);
        btnSupprimer.setPrefWidth(40);
        btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");

        if (deleteIconImage != null) {
            ImageView deleteIcon = new ImageView(deleteIconImage);
            deleteIcon.setFitHeight(22);
            deleteIcon.setFitWidth(21);
            deleteIcon.setPreserveRatio(true);
            btnSupprimer.setGraphic(deleteIcon);
        } else {
            btnSupprimer.setText("🗑");
        }

        btnSupprimer.setOnAction(e -> supprimerRecompense(recompense));

        boutonsVBox.getChildren().addAll(btnModifier, btnSupprimer);
        HBox.setMargin(boutonsVBox, new Insets(0, 0, 0, 90));

        recompenseHBox.getChildren().addAll(texteVBox, boutonsVBox);
        return recompenseHBox;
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
                    recompenseServices.delete(recompense);
                    loadData(); // Refresh data after deletion
                } catch (Exception e) {
                    showAlert("Erreur", "Erreur lors de la suppression : " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    private void generatePDF() {
        try {
            List<Recompense> recompenses = filteredRecompenses; // Use filtered list for PDF
            String pdfPath = pdfService.generateAllRecompensesPDF(recompenses);
            if (pdfPath != null) {
                File file = new File(pdfPath);
                if (file.exists()) {
                    java.awt.Desktop.getDesktop().open(file);
                } else {
                    showAlert("Erreur", "Le fichier PDF n'a pas été trouvé.");
                }
            } else {
                showAlert("Erreur", "Échec de la génération du PDF.");
            }
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la génération du PDF : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    @FXML
    private void naviguerAjouterRecompense(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/AjouterRecompense.fxml"));
            recompensesVBox.getScene().setRoot(root);
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la navigation : " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void retourListeEnigmes(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/AfficherEnigme.fxml"));
            recompensesVBox.getScene().setRoot(root);
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la navigation : " + e.getMessage());
            e.printStackTrace();
        }
    }
}