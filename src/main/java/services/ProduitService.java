package Services;

import Models.Commande;
import Models.Produit;
import Utils.MyDB;
import net.glxn.qrgen.QRCode;
import net.glxn.qrgen.image.ImageType;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitService {
     Connection connection;

    public ProduitService() {
        this.connection = MyDB.getInstance().getConn();
    }
    public String GenerateQrev(Produit ev) throws FileNotFoundException, IOException {
        String evInfo = "Nom de produit  : " + ev.getNom() + "\n" +
                "Description: " + ev.getDescription() + "\n" +
                "Prix de produit: " + ev.getPrix() + "\n" + "\n";

        ByteArrayOutputStream out = QRCode.from(evInfo).to(ImageType.JPG).stream();
        String filename = ev.getNom() + "_QrCode.jpg";
        File f = new File("C:\\xampp\\htdocs\\xchangex\\imgQr\\qrcode\\" + filename);
        FileOutputStream fos = new FileOutputStream(f);
        fos.write(out.toByteArray());
        fos.flush();

        System.out.println("QR code généré avec succès");
        return filename;
    }
    public void addProduit(Produit produit) throws SQLException {
        String query = "INSERT INTO produit (nom, description, prix, categorie, quantite, image) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, produit.getNom());
            stmt.setString(2, produit.getDescription());
            stmt.setDouble(3, produit.getPrix());
            stmt.setString(4, produit.getCategorie());
            stmt.setInt(5, produit.getQuantite());
            stmt.setString(6, produit.getImage());
            stmt.executeUpdate();
        }
    }

    public Produit getProduitById(int id) throws SQLException {
        String query = "SELECT * FROM produit WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getDouble("prix"),
                        rs.getString("categorie"),
                        rs.getInt("quantite"),
                        rs.getString("image")
                );
            }
        }
        return null;
    }

    public List<Produit> getAllProduits() throws SQLException {
        List<Produit> produits = new ArrayList<>();
        String query = "SELECT * FROM produit";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                produits.add(new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getDouble("prix"),
                        rs.getString("categorie"),
                        rs.getInt("quantite"),
                        rs.getString("image")
                ));
            }
        }
        return produits;
    }

    public void updateProduit(Produit produit) throws SQLException {
        String query = "UPDATE produit SET nom = ?, description = ?, prix = ?, categorie = ?, quantite = ?, image = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, produit.getNom());
            stmt.setString(2, produit.getDescription());
            stmt.setDouble(3, produit.getPrix());
            stmt.setString(4, produit.getCategorie());
            stmt.setInt(5, produit.getQuantite());
            stmt.setString(6, produit.getImage());
            stmt.setInt(7, produit.getId());
            stmt.executeUpdate();
        }
    }

    public void deleteProduit(int id) throws SQLException {
        String query = "DELETE FROM produit WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public List<Produit> getTopSellingProducts(int limit) throws SQLException {
        List<Produit> topProducts = new ArrayList<>();
        String query = "SELECT p.id, p.nom, p.description, p.prix, p.categorie, p.quantite, p.image, SUM(dc.quantite) AS total_sold " +
                "FROM produit p " +
                "JOIN DetailsCommande dc ON p.id = dc.id_produit " +
                "GROUP BY p.id, p.nom, p.description, p.prix, p.categorie, p.quantite, p.image " +
                "ORDER BY total_sold DESC LIMIT ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                topProducts.add(new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getDouble("prix"),
                        rs.getString("categorie"),
                        rs.getInt("quantite"),
                        rs.getString("image"),
                        rs.getInt("total_sold")
                ));
            }
        }
        return topProducts;
    }

    public List<Produit> getProductInventoryLevels() throws SQLException {
        List<Produit> inventoryLevels = new ArrayList<>();
        String query = "SELECT * FROM produit ORDER BY quantite ASC"; // Order by lowest stock first
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                inventoryLevels.add(new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getDouble("prix"),
                        rs.getString("categorie"),
                        rs.getInt("quantite"),
                        rs.getString("image")
                ));
            }
        }
        return inventoryLevels;
    }



}