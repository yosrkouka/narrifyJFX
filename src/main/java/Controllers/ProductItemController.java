package Controllers;

import Models.Produit;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ProductItemController {
    private int productId ;
    private AdminInterfaceController mainController;
    private ClientInterfaceController mainController2;

    public void setMainController2(ClientInterfaceController mainController2) {
        this.mainController2 = mainController2;
    }

    public void setMainController(AdminInterfaceController mainController) {
        this.mainController = mainController;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    @FXML
    private ImageView img;

    @FXML
    private Label categorie;

    @FXML
    private Label quantité;

    @FXML
    private Label prix;

    @FXML
    private Label nom;

    @FXML
    private Label desc;

    public void setData(Produit p){
        setProductId(p.getId());
        if (p.getImage() != null && !p.getImage().isEmpty()) {
            img.setImage(new Image(p.getImage()));
        }
        nom.setText(p.getNom());
        desc.setText(p.getDescription());
        prix.setText(String.valueOf(p.getPrix()));
        quantité.setText(String.valueOf(p.getQuantite()));
        categorie.setText(p.getCategorie());
    }
    @FXML
    void edit(ActionEvent event) throws Exception{
        if(mainController!=null) {
            mainController.switchPanels(4);
            mainController.setProduitId(getProductId());
            mainController.fillmodifyForm();
        }
    }

    @FXML
    void delete(ActionEvent event) throws Exception {
        mainController.deleteProduct(getProductId());
    }
}
