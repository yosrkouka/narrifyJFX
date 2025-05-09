package Controllers;

import Models.Commande;
import Models.Produit;
import Models.SalesData;
import Services.AcheteurService;
import Services.CommandeService;
import Services.ProduitService;
import Utils.CloudinaryUploader;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class AdminInterfaceController implements Initializable {

    private int produitId;
    private String activePanel;

    @FXML
    private ScrollPane commandeList;

    @FXML
    private VBox commanditemContainer;

    @FXML
    private VBox commandes;
    @FXML
    private ScrollPane productList;
    @FXML
    private VBox modifycommands;

    @FXML
    private TextField quantiteProduit;

    @FXML
    private TextArea descProduit1;

    @FXML
    private TextField quantiteProduit1;

    @FXML
    private HBox commandeLink;

    @FXML
    private Label errAjout;

    @FXML
    private TextField recherche;

    @FXML
    private VBox products;

    @FXML
    private TextArea descProduit;

    @FXML
    private VBox modifyproduct;

    @FXML
    private TextField prixProduit1;

    @FXML
    private Label errAjout1;

    @FXML
    private HBox DashboardLinnk;

    @FXML
    private ImageView impProduit;

    @FXML
    private TextField nomProduit1;

    @FXML
    private HBox ProductLink;

    @FXML
    private ChoiceBox<String> CategorieProduit;

    @FXML
    private VBox addproduct;

    @FXML
    private TextField nomProduit;

    @FXML
    private ChoiceBox<String> CategorieProduit1;

    @FXML
    private ImageView impProduit1;

    @FXML
    private VBox dashboard;

    @FXML
    private TextField prixProduit;

    @FXML
    private VBox productItemsContainer;

    @FXML
    private LineChart<String, Number> Ventes;

    @FXML
    private BarChart<String, Number> Stocks;

    @FXML
    private PieChart TopVendu;

    @FXML
    private CategoryAxis xAxis;

    @FXML
    private NumberAxis yAxis;

    @FXML
    private CategoryAxis categoryAxis;

    @FXML
    private NumberAxis quantityAxis;


    ProduitService ps = new ProduitService();
    CommandeService cs = new CommandeService();
    AcheteurService as = new AcheteurService();

    private String uploadedImageUrl;

    public String getUploadedImageUrl() {
        return uploadedImageUrl;
    }

    public void setUploadedImageUrl(String uploadedImageUrl) {
        this.uploadedImageUrl = uploadedImageUrl;
    }

    public int getProduitId() {
        return produitId;
    }

    public void setProduitId(int produitId) {
        this.produitId = produitId;
    }

    @FXML
    void goToProduits(ActionEvent event) throws Exception {
        switchPanels(1);
    }

    @FXML
    void goToCommandes(ActionEvent event) throws Exception {
        switchPanels(2);
    }

    @FXML
    void goToDashboard(ActionEvent event) throws Exception {
        switchPanels(3);
    }

    @FXML
    void annulAjout(ActionEvent event) {
        clearFormProduit();
    }

    @FXML
    void ModifProduit(ActionEvent event) throws Exception {
        modifyProduct();
    }

    @FXML
    void AjoutProduit(ActionEvent event) throws Exception {
        addProduct();
        switchPanels(1);
    }

    void switchPanels(int panel) throws Exception {
        commandes.setVisible(false);
        products.setVisible(false);
        dashboard.setVisible(false);
        addproduct.setVisible(false);
        modifycommands.setVisible(false);
        modifyproduct.setVisible(false);
        addproduct.setManaged(true);
        modifyproduct.setManaged(true);
        switch (panel) {
            case 1:
                activePanel = "produits";
                loadProducts();
                products.setVisible(true);
                addproduct.setVisible(true);
                break;
            case 2:
                activePanel = "commandes";
                loadCommands();
                modifycommands.setManaged(false);
                commandes.setVisible(true);
                break;
            case 3:
                activePanel = "dashboard";
                loadTopSellingProducts();
                loadProductInventoryLevels();
                loadSalesPerformance();
                addproduct.setManaged(false);
                modifyproduct.setManaged(false);
                modifycommands.setManaged(false);
                dashboard.setVisible(true);
                break;
            case 4:
                products.setVisible(true);
                modifyproduct.setVisible(true);
        }
    }

    private void performSearch(String searchText) {
        try {
            if (activePanel.equals("produits")) {
                filterProducts(searchText);
            } else if (activePanel.equals("commandes")) {
                filterCommands(searchText);
            } else if (activePanel.equals("dashboard")) {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void filterProducts(String searchText) throws Exception{
            List<Produit> filteredProducts = ps.getAllProduits().stream()
                    .filter(product -> product.getNom().toLowerCase().contains(searchText.toLowerCase()))
                    .toList();

        productItemsContainer.getChildren().clear();
        for (Produit product : filteredProducts) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ProductItem.fxml"));
                HBox productItem = loader.load();
                ProductItemController productItemController = loader.getController();
                productItemController.setData(product);
                productItemController.setMainController(this);
                productItemsContainer.getChildren().add(productItem);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void filterCommands(String searchText) throws Exception {
        if (searchText == null) {
            searchText = "";
        }
        String finalSearchText = searchText;
        List<Commande> filteredCommands = cs.getAllCommandes().stream()
                .filter(commande -> {
                    if (commande == null) {
                        return false;
                    }
                    String acheteurName = "";
                    try {
                        acheteurName = as.getAcheteurById(commande.getIdAcheteur()).getNom();
                    } catch (Exception e) {
                        System.err.println("Error fetching acheteur name for commande ID: " + commande.getIdAcheteur());
                        e.printStackTrace();
                    }
                    if (acheteurName == null) {
                        acheteurName = "";
                    }
                    String totalAsString = String.valueOf(commande.getTotal());

                    return acheteurName.toLowerCase().contains(finalSearchText.toLowerCase())
                            || totalAsString.contains(finalSearchText);
                })
                .toList();
        commanditemContainer.getChildren().clear();
        for (Commande commande : filteredCommands) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/CommandItem.fxml"));
                VBox commandItem = loader.load();
                CommandItemController commandItemController = loader.getController();
                commandItemController.setData(commande);
                commandItemController.setMainController(this);
                commanditemContainer.getChildren().add(commandItem);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    public void loadProductInventoryLevels() {
        try {
            List<Produit> inventoryLevels = ps.getProductInventoryLevels();
            Stocks.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Stocks");
            for (Produit produit : inventoryLevels) {
                series.getData().add(new XYChart.Data<>(produit.getNom(), produit.getQuantite()));
            }
            Stocks.getData().add(series);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void loadSalesPerformance() {
        try {
            List<SalesData> salesData = cs.getSalesPerformanceOverTime("%Y-%m");
            Ventes.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Ventes");
            for (SalesData data : salesData) {
                series.getData().add(new XYChart.Data<>(data.getTimePeriod(), data.getTotalSales()));
            }
            Ventes.getData().add(series);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void loadTopSellingProducts() {
        try {
            List<Produit> topProducts = ps.getTopSellingProducts(5);
            TopVendu.getData().clear();
            for (Produit produit : topProducts) {
                TopVendu.getData().add(new PieChart.Data(produit.getNom(), produit.getTotal_sold()));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleImageUpload(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichier Image", "*.png", "*.jpg", "*.jpeg")
        );
        File imgFile = fileChooser.showOpenDialog(null);
        if (imgFile != null) {
            String imageUrl = CloudinaryUploader.uploadImage(imgFile.getAbsolutePath());
            if (imageUrl != null) {
                System.out.println("Image uploaded successfully: " + imageUrl);
                impProduit.setImage(new Image(imageUrl));
                setUploadedImageUrl(imageUrl);
            } else {
                System.out.println("Image upload failed!");
            }
        }
    }

    @FXML
    private void handleImageUpload1(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichier Image", "*.png", "*.jpg", "*.jpeg")
        );
        File imgFile = fileChooser.showOpenDialog(null);
        if (imgFile != null) {
            String imageUrl = CloudinaryUploader.uploadImage(imgFile.getAbsolutePath());
            if (imageUrl != null) {
                System.out.println("Image uploaded successfully: " + imageUrl);
                impProduit1.setImage(new Image(imageUrl));
                setUploadedImageUrl(imageUrl);
            } else {
                System.out.println("Image upload failed!");
            }
        }
    }


    public void fillmodifyForm() throws Exception {
        Produit p = ps.getProduitById(getProduitId());
        nomProduit1.setText(p.getNom());
        descProduit1.setText(p.getDescription());
        prixProduit1.setText(String.valueOf(p.getPrix()));
        CategorieProduit1.setValue(p.getCategorie());
        quantiteProduit1.setText(String.valueOf(p.getQuantite()));
        impProduit1.setImage(new Image(p.getImage()));
    }

    public void clearFormProduit() {
        nomProduit.setText("");
        descProduit.setText("");
        prixProduit.setText("");
        CategorieProduit.setValue(null);
        quantiteProduit.setText("");
        impProduit.setImage(new Image(getClass().getResource("/Images/image.png").toString()));
        nomProduit1.setText("");
        descProduit1.setText("");
        prixProduit1.setText("");
        CategorieProduit1.setValue(null);
        quantiteProduit1.setText("");
        impProduit1.setImage(new Image(getClass().getResource("/Images/image.png").toString()));

    }

    public boolean validationFormProduit() {
        if (nomProduit.getText().trim().isEmpty()) {
            errAjout.setText("Veuillez donner le nom du produit a ajouter");
            return (false);
        }
        if (descProduit.getText().trim().isEmpty()) {
            errAjout.setText("Veuillez donner la description du produit a ajouter");

            return (false);
        }
        if (prixProduit.getText().trim().isEmpty() || Double.parseDouble(prixProduit.getText()) <= 0) {
            errAjout.setText("Veuillez donner un prix correct pour le produit a ajouter");
            return (false);
        }
        if (CategorieProduit.getValue() == null || CategorieProduit.getValue().equals("Categories")) {
            errAjout.setText("Veuillez sélectionner une catégorie valide pour le produit à ajouter");
            return false;
        }
        if (quantiteProduit.getText().trim().isEmpty() || Integer.parseInt(quantiteProduit.getText()) <= 0) {
            errAjout.setText("Veuillez donner une quantité correct pour le produit a ajouter");
            return (false);
        }
        if (getUploadedImageUrl() == null) {
            errAjout.setText("Veuillez inserer l'image du produit a ajouter");
            return (false);
        }
        errAjout.setText("");
        return (true);
    }

    public boolean validationFormProduit1() {
        if (nomProduit1.getText().trim().isEmpty()) {
            errAjout1.setText("Veuillez donner le nom du produit a ajouter");
            return (false);
        }
        if (descProduit1.getText().trim().isEmpty()) {
            errAjout1.setText("Veuillez donner la description du produit a ajouter");
            return (false);
        }
        if (prixProduit1.getText().trim().isEmpty() || Double.parseDouble(prixProduit1.getText()) <= 0) {
            errAjout1.setText("Veuillez donner un prix correct pour le produit a ajouter");
            return (false);
        }
        if (CategorieProduit1.getValue() == null || CategorieProduit1.getValue().equals("Categories")) {
            errAjout1.setText("Veuillez sélectionner une catégorie valide pour le produit à ajouter");
            return false;
        }
        if (quantiteProduit1.getText().trim().isEmpty() || Integer.parseInt(quantiteProduit1.getText()) <= 0) {
            errAjout1.setText("Veuillez donner une quantité correct pour le produit a ajouter");
            return (false);
        }
        if (impProduit1.getImage().getUrl().isEmpty()) {
            errAjout1.setText("Veuillez inserer l'image du produit a ajouter");
            return (false);
        }
        errAjout1.setText("");
        return (true);
    }

    public void loadProducts() throws Exception {
        List<Produit> produits = ps.getAllProduits();
        productItemsContainer.getChildren().clear();
        for (Produit product : produits) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ProductItem.fxml"));
                HBox productItem = loader.load();
                ProductItemController productItemController = loader.getController();
                productItemController.setData(product);
                productItemController.setMainController(this);
                productItemsContainer.getChildren().add(productItem);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void loadCommands() throws Exception {
        List<Commande> commandes = cs.getAllCommandes();
        commanditemContainer.getChildren().clear();
        for (Commande commande : commandes) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/CommandItem.fxml"));
                VBox commandItem = loader.load();
                CommandItemController commandItemController = loader.getController();
                commandItemController.setData(commande);
                commandItemController.setMainController(this);
                commanditemContainer.getChildren().add(commandItem);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void modifyProduct() throws Exception {
        if (validationFormProduit1()) {
            String imageUrl = getUploadedImageUrl() != null ? getUploadedImageUrl() : ps.getProduitById(getProduitId()).getImage();
            Produit p = new Produit(
                    getProduitId(),
                    nomProduit1.getText().trim(),
                    descProduit1.getText().trim(),
                    Double.parseDouble(prixProduit1.getText().trim()),
                    CategorieProduit1.getValue().trim(),
                    Integer.parseInt(quantiteProduit1.getText().trim()),
                    imageUrl
            );
            ps.updateProduit(p);
            clearFormProduit();
            switchPanels(1);
        }
    }

    public void addProduct() throws Exception {
        if (validationFormProduit()) {
            Produit p = new Produit(
                    nomProduit.getText().trim(),
                    descProduit.getText().trim(),
                    Double.parseDouble(prixProduit.getText().trim()),
                    CategorieProduit.getValue().trim(),
                    Integer.parseInt(quantiteProduit.getText().trim()),
                    getUploadedImageUrl()
            );
            System.out.println(p);
            ps.addProduit(p);
            clearFormProduit();
        }
    }

    public void deleteProduct(int id) throws Exception {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Êtes-vous sûr de vouloir supprimer ce produit ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    ps.deleteProduit(id);
                    System.out.println("Produit avec ID " + id + " supprimé.");
                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("Erreur lors de la suppression du produit.");
                }
            } else {
                System.out.println("Suppression annulée.");
            }
        });
        switchPanels(1);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
                ObservableList<String> categories = FXCollections.observableArrayList(
                        "Categories", "Books", "Accessories", "Clothes"
                );
                CategorieProduit.setItems(categories);
                CategorieProduit.setValue("Categories");
                CategorieProduit.setItems(categories);
            switchPanels(1);
            recherche.textProperty().addListener((observable, oldValue, newValue) -> {
                if (activePanel != null) {
                    performSearch(newValue);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
        products.setVisible(true);
    }
}
    
