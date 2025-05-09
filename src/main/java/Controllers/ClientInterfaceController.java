package Controllers;


import jakarta.mail.Authenticator;
import jakarta.mail.Message;                 // contient RecipientType
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;
import com.twilio.type.PhoneNumber;                 // ✔
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import Models.Acheteur;
import Models.Commande;
import Models.DetailCommande;
import Models.Produit;
import Services.*;
import com.stripe.exception.StripeException;
import com.twilio.Twilio;

import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import java.net.URL;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

import com.stripe.exception.StripeException;
import javafx.stage.Stage;

public class ClientInterfaceController implements Initializable {
    @FXML
    private ScrollPane commandeList;

    @FXML
    private VBox commanditemContainer;

    @FXML
    private VBox productItemsContainer;
    private final StripeService stripeService = new StripeService();
    private final CommandeService commandeService = new CommandeService();
    private final AcheteurService acheteurService = new AcheteurService();

    @FXML
    private HBox commandeLink;

    @FXML
    private TextField inputCaptcha;

    @FXML
    private TextField adresseLivraison;

    @FXML
    private TextField recherche;

    @FXML
    private VBox products;

    @FXML
    private VBox panier;

    @FXML
    private VBox commandes;

    @FXML
    private Label captchaLabel;

    @FXML
    private Label error;

    @FXML
    private Label total;

    @FXML
    private HBox ProductLink;

    @FXML
    private VBox panierItems;

    @FXML
    private Label estimastionLivraison;

    @FXML
    private ScrollPane productList;

    @FXML
    private Circle dot;

    private String activePanel;
    ProduitService ps = new ProduitService();
    CommandeService cs = new CommandeService();
    AcheteurService as = new AcheteurService();
    DetailCommandeService dc = new DetailCommandeService();
    private String currentCaptcha;
    private List<DetailCommande> cartItems = new ArrayList<>();
    public static final String ACCOUNT_SID = "AC37fe287f749f857986973c4729c39662";
    public static final String AUTH_TOKEN = "529fce9156ce34f6df8d1f0dcccd03d1";
    public static final String TWILIO_PHONE_NUMBER = "+19786473299";

    public void addToPanier(int produitId, int quantity) throws Exception {
        for (DetailCommande detailCommande : cartItems) {
            if (detailCommande.getIdProduit() == produitId) {
                detailCommande.setQuantite(detailCommande.getQuantite() + quantity);
                double updatedPrice = ps.getProduitById(produitId).getPrix() * detailCommande.getQuantite();
                detailCommande.setPrix(updatedPrice);
                updateDotVisibility();
                System.out.println("Updated quantity for product ID=" + produitId);
                return;
            }
        }
        DetailCommande detailCommande = new DetailCommande();
        detailCommande.setIdProduit(produitId);
        detailCommande.setQuantite(quantity);
        double initialPrice = ps.getProduitById(produitId).getPrix() * quantity;
        detailCommande.setPrix(initialPrice);
        cartItems.add(detailCommande);
        updateDotVisibility();
        System.out.println("Product added to cart: ID=" + produitId + ", Quantity=" + quantity);
    }

    public void showPanierItems() {
        panierItems.getChildren().clear();
        double Total = 0;
        for (DetailCommande detailCommande : cartItems) {
            try {
                Total += detailCommande.getPrix();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ProductItemClient.fxml"));
                HBox productItem = loader.load();
                Produit product = ps.getProduitById(detailCommande.getIdProduit());
                ProductItemClientController productItemController = loader.getController();
                productItemController.setData(product);
                productItemController.setMainController(this);
                productItemController.setQuantity(String.valueOf(detailCommande.getQuantite()));
                productItemController.setIsInCart(true);
                panierItems.getChildren().add(productItem);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        total.setText(String.valueOf(Total));
        total.setText(String.format("%.2f €", Total));


    }

    private void updateDotVisibility() {
        dot.setVisible(!cartItems.isEmpty());
    }

    boolean verifCommandForm() {
        if (adresseLivraison.getText().trim().isEmpty()) {
            error.setText("Veuillez saisir l'adresse de livraison");
            return false;
        }
        if (inputCaptcha.getText().trim().isEmpty()) {
            error.setText("Verifier que vous etes un humain");
        }
        if (!validateCaptcha()) {
            error.setText("CAPTCHA invalide , Réessayer");
            generateCaptcha();
            return false;
        }
        if(cartItems.isEmpty()){
            error.setText("Votre Panier est vide");
            return false;
        }
        error.setText("");
        return true;
    }

    public void saveCartToDatabase() throws SQLException {
        Commande commande = new Commande();
        commande.setIdAcheteur(1);
        commande.setTotal(calculateCartTotal());
        commande.setAdresseLivraison(adresseLivraison.getText().trim());
        commande.setDateLivraisonEstimee(new Date());
        CommandeService commandeService = new CommandeService();
        int commandeId = commandeService.addCommandeAndGetId(commande);
        DetailCommandeService detailCommandeService = new DetailCommandeService();
        for (DetailCommande detailCommande : cartItems) {
            detailCommande.setIdCommande(commandeId);
            detailCommandeService.addDetailCommande(detailCommande);
        }
        cartItems.clear();
        updateDotVisibility();

    }
    public int saveCartToDatabasee() throws SQLException {
        Commande commande = new Commande();
        commande.setIdAcheteur(1);
        commande.setTotal(calculateCartTotal());
        commande.setAdresseLivraison(adresseLivraison.getText().trim());
        commande.setDateLivraisonEstimee(new Date());
        CommandeService commandeService = new CommandeService();
        int commandeId = commandeService.addCommandeAndGetId(commande);
        DetailCommandeService detailCommandeService = new DetailCommandeService();
        for (DetailCommande detailCommande : cartItems) {
            detailCommande.setIdCommande(commandeId);
            detailCommandeService.addDetailCommande(detailCommande);
        }
        cartItems.clear();
        updateDotVisibility();
        return commandeId;
    }

    private double calculateCartTotal() {
        double total = 0;
        for (DetailCommande detailCommande : cartItems) {
            total += detailCommande.getPrix();
        }
        return total;
    }

    public void generateCaptcha() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder captcha = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 6; i++) {
            captcha.append(chars.charAt(random.nextInt(chars.length())));
        }
        currentCaptcha = captcha.toString();
        captchaLabel.setText(currentCaptcha);
        captchaLabel.setRotate(random.nextDouble() * 10 - 5);
    }

    public boolean validateCaptcha() {
        String userInput = inputCaptcha.getText().trim();
        return userInput.equals(currentCaptcha);
    }

    @FXML
    public void refreshCaptcha(MouseEvent event) {
        generateCaptcha();
    }

    @FXML
    void ConfirmerCommand(ActionEvent event) {

        if (!verifCommandForm()) return;

        try {
            // 1. Crée la session Stripe
            com.stripe.model.checkout.Session session = stripeService.createCheckoutSession(cartItems, ps);

            // 2. Ouvre un WebView vers la page Stripe
            WebView webView = new WebView();
            WebEngine engine = webView.getEngine();
            engine.load(session.getUrl());

            Stage paymentStage = new Stage();
            paymentStage.setTitle("Paiement sécurisé");
            paymentStage.setScene(new Scene(webView, 900, 700));
            paymentStage.show();

            /* 3. Surveille l'URL pour savoir si l'utilisateur valide ou annule */
            engine.locationProperty().addListener((obs, oldLoc, newLoc) -> {

                /* ------- PAIEMENT VALIDÉ ------------------------------------ */
                /* ... WebView Stripe ... */

                /* ------- PAIEMENT VALIDÉ ------------------------------------ */
                if (newLoc.startsWith("http://localhost:4242/success")) {
                    paymentStage.close();

                    try {
                        /* ---------------- DB ---------------- */
                        int idCmd   = saveCartToDatabasee();
                        Commande cmd       = commandeService.findById(idCmd);
                        Acheteur acheteur  = acheteurService.findById(cmd.getIdAcheteur());

                        /* ---------------- MAIL -------------- */
                        final String GMAIL_USER     = "anasallam02@gmail.com";
                        final String GMAIL_APP_PASS = "edgenogpcelidmwc";

                        System.out.println("Début de la configuration email...");
                        Properties props = new Properties();
                        props.put("mail.smtp.auth", "true");
                        props.put("mail.smtp.starttls.enable", "true");
                        props.put("mail.smtp.host", "smtp.gmail.com");
                        props.put("mail.smtp.port", "587");

                        System.out.println("Configuration des propriétés SMTP terminée");

                        Session mailSession = Session.getInstance(
                                props,
                                new Authenticator() {
                                    @Override
                                    protected PasswordAuthentication getPasswordAuthentication() {
                                        System.out.println("Tentative d'authentification avec Gmail...");
                                        return new PasswordAuthentication(GMAIL_USER, GMAIL_APP_PASS);
                                    }
                                });

                        System.out.println("Session mail créée avec succès");

                        String corps =
                                "Bonjour " + acheteur.getNom() + ",\n\n" +
                                        "Votre paiement de " + String.format("%.2f TND", cmd.getTotal()) + " a bien été reçu.\n" +
                                        "Adresse : " + cmd.getAdresseLivraison() + "\n" +
                                        "Livraison estimée : " + new SimpleDateFormat("dd/MM/yyyy")
                                        .format(cmd.getDateLivraisonEstimee()) + "\n\n" +
                                        "Merci pour votre confiance.\nNarrify.";

                        System.out.println("Corps du message préparé");

                        try {
                            MimeMessage email = new MimeMessage(mailSession);
                            System.out.println("Création du message MIME...");
                            
                            email.setFrom(new InternetAddress(GMAIL_USER, "Narrify Shop"));
                            System.out.println("Expéditeur défini: " + GMAIL_USER);
                            
                            email.setRecipient(Message.RecipientType.TO,
                                    new InternetAddress(acheteur.getEmail()));
                            System.out.println("Destinataire défini: " + acheteur.getEmail());
                            
                            email.setSubject("Confirmation de commande #" + cmd.getId(),
                                    java.nio.charset.StandardCharsets.UTF_8.name());
                            System.out.println("Sujet défini");
                            
                            email.setText(corps, java.nio.charset.StandardCharsets.UTF_8.name());
                            System.out.println("Corps du message défini");

                            System.out.println("Tentative d'envoi de l'email...");
                            Transport.send(email);
                            System.out.println("Email envoyé avec succès!");

                        } catch (MessagingException me) {
                            System.err.println("Erreur lors de l'envoi de l'email:");
                            System.err.println("Type d'erreur: " + me.getClass().getName());
                            System.err.println("Message d'erreur: " + me.getMessage());
                            if (me.getCause() != null) {
                                System.err.println("Cause: " + me.getCause().getMessage());
                            }
                            throw me;
                        }

                        /* ---------------- SMS Twilio -------- */
                        final String TWILIO_SID   = "ACc8182b429162c71e998b43bb52e481b9";
                        final String TWILIO_TOKEN = "fae2fe3f3fbb7084121f11bf2bc21ddb";
                        final String TWILIO_FROM  = "+19786627507";

                        Twilio.init(TWILIO_SID, TWILIO_TOKEN);
                        com.twilio.rest.api.v2010.account.Message.creator(
                                        new PhoneNumber(acheteur.getTelephone()),
                                        new PhoneNumber(TWILIO_FROM),
                                        "Commande #" + cmd.getId() + " confirmée (" +
                                                String.format("%.2f TND", cmd.getTotal()) +
                                                "). Livraison le " + new SimpleDateFormat("dd/MM")
                                                .format(cmd.getDateLivraisonEstimee()) + ".")
                                .create();

                        /* -------------- UI OK --------------- */
                        cartItems.clear();
                        updateDotVisibility();
                        showAlert("Merci !", "Paiement validé",
                                "Commande enregistrée – e-mail et SMS envoyés.");
                        switchPanels(1);

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        String errorMessage = "Erreur détaillée : " + ex.getMessage();
                        if (ex.getCause() != null) {
                            errorMessage += "\nCause : " + ex.getCause().getMessage();
                        }
                        showAlert("Erreur", "La notification a échoué",
                                errorMessage + "\nContactez le support.");
                    }
                }



                /* ------- PAIEMENT ANNULÉ ---------------------------------- */
                if (newLoc.startsWith("http://localhost:4242/cancel")) {
                    paymentStage.close();
                    showAlert("Paiement annulé",
                            "Transaction interrompue",
                            "Vous pouvez réessayer quand vous voulez.");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de créer la session Stripe",
                    "Vérifiez vos clés ou votre connexion.");
        }
    }
    //
    /* ---------- 1. E-mail via Gmail SMTP (OAuth 2 ou mot de passe d'application) ---------- */



    @FXML
    void goToProduits(ActionEvent event) throws Exception {
        switchPanels(1);
    }

    @FXML
    void goToCommandes(ActionEvent event) throws Exception {
        switchPanels(2);
    }

    @FXML
    void GoToPanier(ActionEvent event) throws Exception {
        if (cartItems.isEmpty()) {
            showAlert("Panier vide", "Votre panier est vide.", "Ajoutez des produits au panier avant de continuer.");
        } else {
            showPanierItems();
            generateCaptcha();
            switchPanels(3);
        }
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void loadProducts() throws Exception {
        List<Produit> produits = ps.getAllProduits();
        productItemsContainer.getChildren().clear();
        for (Produit product : produits) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ProductItemClient.fxml"));
                HBox productItem = loader.load();
                ProductItemClientController productItemController = loader.getController();
                productItemController.setData(product);
                productItemController.setMainController(this);
                productItemsContainer.getChildren().add(productItem);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void loadCommands() throws Exception {
        List<Commande> allCommandes = cs.getAllCommandes();
        commanditemContainer.getChildren().clear();

        // Filter commands for the logged-in user
        for (Commande commande : allCommandes) {
            if (commande.getIdAcheteur() == 1) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/CommandItem.fxml"));
                    VBox commandItem = loader.load();
                    CommandItemController commandItemController = loader.getController();
                    commandItemController.setData(commande);
                    commandItemController.setMainController2(this);
                    commanditemContainer.getChildren().add(commandItem);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void removeFromCart(int produitId) {
        System.out.println("Removing product ID: " + produitId);
        boolean removed = cartItems.removeIf(detailCommande -> {
            boolean match = detailCommande.getIdProduit() == produitId;
            if (match) {
                System.out.println("Removed product ID: " + produitId);
            }
            return match;
        });
        if (!removed) {
            System.out.println("Product ID " + produitId + " not found in cart.");
        }
        showPanierItems();
        updateDotVisibility();
    }

    @FXML
    void emptyCart(MouseEvent event) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Vider le panier");
        confirmation.setHeaderText("Êtes-vous sûr de vouloir vider le panier ?");
        confirmation.setContentText("Cette action supprimera tous les produits du panier.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                cartItems.clear();
                total.setText("0.0");
                showPanierItems();
                updateDotVisibility();
                showAlert("Panier vidé", "Votre panier a été vidé.", "Tous les produits ont été retirés du panier.");
                try {
                    switchPanels(1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }


    void switchPanels(int panel) throws Exception {
        commandes.setVisible(false);
        products.setVisible(false);
        panier.setVisible(false);
        switch (panel) {
            case 1:
                activePanel = "produits";
                loadProducts();
                products.setVisible(true);
                break;
            case 2:
                activePanel = "commandes";
                loadCommands();
                commandes.setVisible(true);
                break;
            case 3:
                activePanel = "panier";
                panier.setVisible(true);
                break;
        }
    }
    private void filterProducts(String searchText) throws Exception{
        List<Produit> filteredProducts = ps.getAllProduits().stream()
                .filter(product -> product.getNom().toLowerCase().contains(searchText.toLowerCase()))
                .toList();

        productItemsContainer.getChildren().clear();
        for (Produit product : filteredProducts) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ProductItemClient.fxml"));
                HBox productItem = loader.load();
                ProductItemClientController productItemController = loader.getController();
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
                commandItemController.setMainController2(this);
                commanditemContainer.getChildren().add(commandItem);
            } catch (IOException e) {
                e.printStackTrace();
            }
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
    private void showQRDialog(String filename){
        String path = "C:\\xampp\\htdocs\\xchangex\\imgQr\\qrcode\\" + filename;
        Image img   = new Image(new File(path).toURI().toString());
        ImageView iv= new ImageView(img);
        iv.setFitWidth(250); iv.setPreserveRatio(true);

        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("QR-Code de votre commande");
        a.setHeaderText("Scannez pour suivre votre commande");
        a.getDialogPane().setContent(iv);
        a.showAndWait();
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            recherche.textProperty().addListener((observable, oldValue, newValue) -> {
                if (activePanel != null) {
                    performSearch(newValue);
                }
            });
            switchPanels(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void pdf(ActionEvent abonn) throws SQLException, IOException {
        long millis = System.currentTimeMillis();
        java.sql.Date DateRapport = new java.sql.Date(millis);

        String DateLyoum = new SimpleDateFormat("yyyyMMddHHmmss", Locale.ENGLISH).format(DateRapport);//yyyyMMddHHmmss
        System.out.println("Date d'aujourdhui : " + DateLyoum);

        com.itextpdf.text.Document document = new com.itextpdf.text.Document();

        

        try {
            PdfWriter.getInstance(document, new FileOutputStream(String.valueOf(DateLyoum + ".pdf")));//yyyy-MM-dd
            document.open();
            Paragraph ph1 = new Paragraph("Voici un rapport détaillé de notre application qui contient tous les historiques des commandes . Pour chaque commande, nous fournissons des informations telles que la date d'Aujourd'hui :" + DateRapport );
            Paragraph ph2 = new Paragraph(".");
            PdfPTable table = new PdfPTable(3);
            PdfPCell cell;

            table.addCell("Adresse de livraison");
            table.addCell("Date de commmande");
            table.addCell("Prix totale de commande ");


            Commande r = new Commande();
            cs.getAllCommandes().forEach(new Consumer<Commande>() {
                @Override
                public void accept(Commande e) {
                    table.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(String.valueOf(e.getAdresseLivraison()));
                    table.addCell(String.valueOf(e.getDateCommande()));
                    table.addCell(String.valueOf(e.getTotal()) + "DT");

                }
            });
            document.add(ph1);
            document.add(ph2);
            document.add(table);
        } catch (Exception e) {
            System.out.println(e);
        }
        document.close();

        ///Open FilePdf
        File file = new File(DateLyoum + ".pdf");
        Desktop desktop = Desktop.getDesktop();
        if (file.exists()) //checks file exists or not
        {
            desktop.open(file); //opens the specified file
        }
    }
}
