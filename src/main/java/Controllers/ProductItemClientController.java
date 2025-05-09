package Controllers;

import Models.Produit;
import Services.ProduitService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ProductItemClientController implements Initializable {
    private int productId;
    private ClientInterfaceController mainController;
    @FXML
    private ImageView QrCode;
    public void setMainController(ClientInterfaceController mainController) {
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

    @FXML
    private TextField quantite;

    @FXML
    private Button BtnDelete;

    ProduitService ps = new ProduitService();


    public void setData(Produit p) throws IOException {
        setProductId(p.getId());
        if (p.getImage() != null && !p.getImage().isEmpty()) {
            img.setImage(new Image(p.getImage()));
        }
        nom.setText(p.getNom());
        desc.setText(p.getDescription());
        prix.setText("Prix :" + String.valueOf(p.getPrix()));
        quantité.setText("Stock : " + String.valueOf(p.getQuantite()));
        categorie.setText(p.getCategorie());

        ////////////// qr code
        String filename = ps.GenerateQrev(p);
        System.out.println("filename lenaaa " + filename);
        String path1="C:\\xampp\\htdocs\\xchangex\\imgQr\\qrcode\\"+filename;
        File file1=new File(path1);
        Image img1 = new Image(file1.toURI().toString());
        //Image image = new Image(getClass().getResourceAsStream("src/utils/img/" + filename));
        QrCode.setImage(img1);

    }

    public void setQuantity(String quantity) {
        quantite.setText(quantity);
        quantite.setEditable(false);
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    void edit(ActionEvent event) throws Exception {
        try {
            int quantity = Integer.parseInt(quantite.getText());
            if (quantity <= 0) {
                showAlert("Quantité invalide", "La quantité doit être supérieure à zéro.", "Veuillez saisir une quantité valide.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Quantité invalide", "La quantité saisie n'est pas un nombre valide.", "Veuillez saisir une quantité valide.");
            return;
        }
        int quantity = Integer.parseInt(quantite.getText());
        if (mainController != null) {
            int availableStock = ps.getProduitById(getProductId()).getQuantite();
            if (quantity <= availableStock) {
                mainController.addToPanier(getProductId(), quantity);
            } else {
                showAlert("Quantité invalide", "La quantité demandée dépasse le stock disponible.",
                        "Stock disponible : " + availableStock + "\nVeuillez saisir une quantité valide.");
            }
        }
    }

    @FXML
    void DeleteFromCart(ActionEvent event) {
        if (mainController != null) {
            System.out.println(getProductId());
            mainController.removeFromCart(getProductId());
        }
        System.out.println(getProductId());
    }

    public void setIsInCart(boolean isInCart) {
        BtnDelete.setManaged(isInCart);
        BtnDelete.setVisible(isInCart);
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        BtnDelete.setVisible(false);
        BtnDelete.setManaged(false);
    }
}
