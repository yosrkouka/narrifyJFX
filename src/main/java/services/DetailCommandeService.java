package Services;

import Models.DetailCommande;
import Utils.MyDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetailCommandeService {
    Connection connection;

    public DetailCommandeService() {
        this.connection = MyDB.getInstance().getConn();
    }

    public void addDetailCommande(DetailCommande detailCommande) throws SQLException {
        String query = "INSERT INTO DetailsCommande (id_commande, id_produit, prix, quantite) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, detailCommande.getIdCommande());
            stmt.setInt(2, detailCommande.getIdProduit());
            stmt.setDouble(3, detailCommande.getPrix());
            stmt.setInt(4, detailCommande.getQuantite());
            stmt.executeUpdate();
        }
    }

    public List<DetailCommande> getDetailCommandeByCommandeId(int idCommande) throws SQLException {
        List<DetailCommande> details = new ArrayList<>();
        String query = "SELECT * FROM DetailsCommande WHERE id_commande = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, idCommande);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                details.add(new DetailCommande(
                        rs.getInt("id"),
                        rs.getInt("id_commande"),
                        rs.getInt("id_produit"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite")
                ));
            }
        }
        return details;
    }

    public void updateDetailCommande(DetailCommande detailCommande) throws SQLException {
        String query = "UPDATE DetailsCommande SET id_commande = ?, id_produit = ?, prix = ?, quantite = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, detailCommande.getIdCommande());
            stmt.setInt(2, detailCommande.getIdProduit());
            stmt.setDouble(3, detailCommande.getPrix());
            stmt.setInt(4, detailCommande.getQuantite());
            stmt.setInt(5, detailCommande.getId());
            stmt.executeUpdate();
        }
    }

    public void deleteDetailCommande(int id) throws SQLException {
        String query = "DELETE FROM DetailsCommande WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}