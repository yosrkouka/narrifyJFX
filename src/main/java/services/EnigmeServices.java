package services;

import models.Enigme;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnigmeServices implements Crud<Enigme> {
    private static Connection conn;

    public EnigmeServices() {
        conn = MyDb.getInstance().getConn();
    }
    @Override
    public void ajouter(Enigme e) {
        String sql = "INSERT INTO enigme (description, reponsec, difficulte, points, storyid) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getDescription());
            ps.setString(2, e.getReponseC());
            ps.setString(3, e.getDifficulte());
            ps.setInt(4, e.getPoints());
            ps.setInt(5, e.getStoryId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erreur ajout: " + ex.getMessage());
        }
    }

    @Override
    public void modifier(Enigme e) {
        String sql = "UPDATE enigme SET description=?, reponsec=?, difficulte=?, points=?, storyid=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getDescription());
            ps.setString(2, e.getReponseC());
            ps.setString(3, e.getDifficulte());
            ps.setInt(4, e.getPoints());
            ps.setInt(5, e.getStoryId());
            ps.setInt(6, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erreur modification: " + ex.getMessage());
        }
    }

    @Override
    public boolean supprimer(int id) {
        String sql = "DELETE FROM enigme WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erreur suppression: " + ex.getMessage());
        }
        return false;
    }

    @Override
    public Enigme recupererParId(int id) {
        String sql = "SELECT * FROM enigme WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Enigme(
                        rs.getInt("id"),
                        rs.getString("description"),
                        rs.getString("reponsec"),
                        rs.getString("difficulte"),
                        rs.getInt("points"),
                        rs.getInt("storyid")
                );
            }
        } catch (SQLException ex) {
            System.out.println("Erreur récupération: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public List<Enigme> recupererTout() {
        List<Enigme> list = new ArrayList<>();
        String sql = "SELECT * FROM enigme";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Enigme e = new Enigme(
                        rs.getInt("id"),
                        rs.getString("description"),
                        rs.getString("reponseC"),
                        rs.getString("difficulte"),
                        rs.getInt("points"),
                        rs.getInt("storyId")
                );
                list.add(e);
            }
        } catch (SQLException ex) {
            System.out.println("Erreur récupération liste: " + ex.getMessage());
        }
        return list;
    }
}
