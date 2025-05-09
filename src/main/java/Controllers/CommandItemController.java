package Controllers;

import Models.Commande;
import Models.DetailCommande;
import Models.Produit;
import Services.AcheteurService;
import Services.CommandeService;
import Services.DetailCommandeService;
import Services.ProduitService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class CommandItemController implements Initializable {

    private AdminInterfaceController mainController;

    private Commande commande ;
    private final DetailCommandeService detailCommandeService = new DetailCommandeService();
    private final ProduitService produitService = new ProduitService();
    private final CommandeService commandeService = new CommandeService();
    private final AcheteurService acheteurService = new AcheteurService();

    private ClientInterfaceController mainController2;

    public void setMainController2(ClientInterfaceController mainController2) {
        this.mainController2 = mainController2;
    }


    public void setMainController(AdminInterfaceController mainController) {
        this.mainController = mainController;
    }

    public Commande getCommande() {
        return commande;
    }

    public void setCommande(Commande commande) {
        this.commande = commande;
    }

    @FXML
    private TableView<DetailCommande> TableDetailProduit;

    @FXML
    private VBox productDetails;

    @FXML
    private Label addresseLivraison;

    @FXML
    private Label total;

    @FXML
    private Label dateCommande;

    @FXML
    private Label username;

    @FXML
    private Label datelivraisonEstime;

    @FXML
    void modifyCommand(ActionEvent event) {
        boolean isVisible = productDetails.isVisible();
        if (isVisible) {
            productDetails.setManaged(false);
            productDetails.setVisible(false);
        } else {
            productDetails.setManaged(true);
            productDetails.setVisible(true);
        }
    }

    @FXML
    void DeleteCommand(ActionEvent event) throws Exception{
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Êtes-vous sûr de vouloir supprimer cet commande ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    commandeService.deleteCommande(getCommande().getId());
                    mainController2.switchPanels(2);
                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("Erreur lors de la suppression du produit.");
                }
            } else {
                System.out.println("Suppression annulée.");
            }
        });
    }

    public void setData(Commande c) throws Exception{
        setCommande(c);
        total.setText("Total : " +String.valueOf(c.getTotal()) + " TND");
        username.setText((acheteurService.getAcheteurById(c.getIdAcheteur())).getNom());
        addresseLivraison.setText("Adresse Livraison : "+c.getAdresseLivraison());
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        dateCommande.setText("Date Commande : "+sdf.format(c.getDateCommande()));
        datelivraisonEstime.setText("Estime Livraison : "+sdf.format(c.getDateLivraisonEstimee()));
        try {
            ObservableList<DetailCommande> purchasedItems = FXCollections.observableArrayList(fetchPurchasedItems(c.getId()));
            populateTableView(purchasedItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<DetailCommande> fetchPurchasedItems(int idCommande) throws Exception {
        List<DetailCommande> purchasedItems = new ArrayList<>();
        List<DetailCommande> details = detailCommandeService.getDetailCommandeByCommandeId(idCommande);

        for (DetailCommande detail : details) {
            int idProduit = detail.getIdProduit();
            Produit produit = produitService.getProduitById(idProduit);

            if (produit != null) {
                // Calculate total price dynamically
                double prixTotal = detail.getQuantite() * detail.getPrix();

                detail.setNomProduit(produit.getNom());
                detail.setPrixUnitaire(detail.getPrix());
                detail.setPrixTotal(prixTotal);

                purchasedItems.add(detail);
            }
        }

        return purchasedItems;
    }
    private void populateTableView(ObservableList<DetailCommande> purchasedItems) {
        // Clear existing columns
        TableDetailProduit.getColumns().clear();

        // Define columns
        TableColumn<DetailCommande, String> nomProduitColumn = new TableColumn<>("Nom Produit");
        nomProduitColumn.setCellValueFactory(cellData -> {
            DetailCommande detail = cellData.getValue();
            return javafx.beans.binding.Bindings.createStringBinding(() -> detail.getNomProduit());
        });

        TableColumn<DetailCommande, Integer> quantiteColumn = new TableColumn<>("Quantité");
        quantiteColumn.setCellValueFactory(cellData -> {
            DetailCommande detail = cellData.getValue();
            return javafx.beans.binding.Bindings.createObjectBinding(() -> detail.getQuantite());
        });

        TableColumn<DetailCommande, Double> prixUnitaireColumn = new TableColumn<>("Prix Unitaire");
        prixUnitaireColumn.setCellValueFactory(cellData -> {
            DetailCommande detail = cellData.getValue();
            return javafx.beans.binding.Bindings.createObjectBinding(() -> detail.getPrixUnitaire());
        });

        TableColumn<DetailCommande, Double> prixTotalColumn = new TableColumn<>("Prix Total");
        prixTotalColumn.setCellValueFactory(cellData -> {
            DetailCommande detail = cellData.getValue();
            return javafx.beans.binding.Bindings.createObjectBinding(() -> detail.getPrixTotal());
        });
        TableDetailProduit.getColumns().addAll(nomProduitColumn, quantiteColumn, prixUnitaireColumn, prixTotalColumn);
        TableDetailProduit.setItems(purchasedItems);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        productDetails.setVisible(false);
        productDetails.setManaged(false);
    }
}
