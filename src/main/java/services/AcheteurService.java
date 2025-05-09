package Services;
import Models.Acheteur;
import Utils.MyDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AcheteurService {
    Connection connection;

    public AcheteurService() {
        this.connection = MyDB.getInstance().getConn();
    }
    public Acheteur findById(int id) throws SQLException {
        return getAcheteurById(id);
    }

    public void addAcheteur(Acheteur acheteur) throws SQLException {
        String query = "INSERT INTO acheteur (nom, email, telephone, adresse) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, acheteur.getNom());
            stmt.setString(2, acheteur.getEmail());
            stmt.setString(3, acheteur.getTelephone());
            stmt.setString(4, acheteur.getAdresse());
            stmt.executeUpdate();
        }
    }

    public Acheteur getAcheteurById(int id) throws SQLException {
        String query = "SELECT * FROM acheteur WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Acheteur(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("email"),
                        rs.getString("telephone"),
                        rs.getString("adresse")
                );
            }
        }
        return null;
    }

    public List<Acheteur> getAllAcheteurs() throws SQLException {
        List<Acheteur> acheteurs = new ArrayList<>();
        String query = "SELECT * FROM acheteur";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                acheteurs.add(new Acheteur(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("email"),
                        rs.getString("telephone"),
                        rs.getString("adresse")
                ));
            }
        }
        return acheteurs;
    }

    public void updateAcheteur(Acheteur acheteur) throws SQLException {
        String query = "UPDATE acheteur SET nom = ?, email = ?, telephone = ?, adresse = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, acheteur.getNom());
            stmt.setString(2, acheteur.getEmail());
            stmt.setString(3, acheteur.getTelephone());
            stmt.setString(4, acheteur.getAdresse());
            stmt.setInt(5, acheteur.getId());
            stmt.executeUpdate();
        }
    }

    public void deleteAcheteur(int id) throws SQLException {
        String query = "DELETE FROM acheteur WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}