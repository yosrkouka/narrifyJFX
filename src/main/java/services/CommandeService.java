package Services;

import Models.Commande;
import Models.SalesData;
import Utils.MyDB;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.glxn.qrgen.QRCode;
import net.glxn.qrgen.image.ImageType;

public class CommandeService {
    Connection connection;

    public Commande findById(int id) throws SQLException {
        return getCommandeById(id);     // simple bridge
    }

    public CommandeService() {
        this.connection = MyDB.getInstance().getConn();
    }





    public void addCommande(Commande commande) throws SQLException {
        String query = "INSERT INTO commande (id_acheteur, total, adresse_livraison, date_livraison_estimee) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, commande.getIdAcheteur());
            stmt.setDouble(2, commande.getTotal());
            stmt.setString(3, commande.getAdresseLivraison());
            stmt.setTimestamp(4, new Timestamp(commande.getDateLivraisonEstimee().getTime()));
            stmt.executeUpdate();
        }
    }


    public Commande getCommandeById(int id) throws SQLException {
        String query = "SELECT * FROM commande WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Commande(
                        rs.getInt("id"),
                        rs.getInt("id_acheteur"),
                        rs.getTimestamp("date_commande"),
                        rs.getDouble("total"),
                        rs.getString("adresse_livraison"),
                        rs.getTimestamp("date_livraison_estimee")
                );
            }
        }
        return null;
    }

    public List<Commande> getAllCommandes() throws SQLException {
        List<Commande> commandes = new ArrayList<>();
        String query = "SELECT * FROM commande";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                commandes.add(new Commande(
                        rs.getInt("id"),
                        rs.getInt("id_acheteur"),
                        rs.getTimestamp("date_commande"),
                        rs.getDouble("total"),
                        rs.getString("adresse_livraison"),
                        rs.getTimestamp("date_livraison_estimee")
                ));
            }
        }
        return commandes;
    }

    public void updateCommande(Commande commande) throws SQLException {
        String query = "UPDATE commande SET id_acheteur = ?, total = ?, adresse_livraison = ?, date_livraison_estimee = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, commande.getIdAcheteur());
            stmt.setDouble(2, commande.getTotal());
            stmt.setString(3, commande.getAdresseLivraison());
            stmt.setTimestamp(4, new Timestamp(commande.getDateLivraisonEstimee().getTime()));
            stmt.setInt(5, commande.getId());
            stmt.executeUpdate();
        }
    }

    public void deleteCommande(int id) throws SQLException {
        String query = "DELETE FROM commande WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public List<SalesData> getSalesPerformanceOverTime(String interval) throws SQLException {
        List<SalesData> salesData = new ArrayList<>();
        String query = "SELECT DATE_FORMAT(date_commande, ?) AS time_period, SUM(total) AS total_sales " +
                "FROM commande " +
                "GROUP BY time_period " +
                "ORDER BY time_period ASC";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, interval); // Example: '%Y-%m' for monthly, '%Y-%m-%d' for daily
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                salesData.add(new SalesData(
                        rs.getString("time_period"),
                        rs.getDouble("total_sales")
                ));
            }
        }
        return salesData;
    }
    public int addCommandeAndGetId(Commande commande) throws SQLException {
        String query = "INSERT INTO commande (id_acheteur, total, adresse_livraison, date_livraison_estimee) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, commande.getIdAcheteur());
            stmt.setDouble(2, commande.getTotal());
            stmt.setString(3, commande.getAdresseLivraison());
            stmt.setTimestamp(4, new Timestamp(commande.getDateLivraisonEstimee().getTime()));
            stmt.executeUpdate();

            // Retrieve the generated ID
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        throw new SQLException("Failed to retrieve the generated Commande ID.");
    }

}
