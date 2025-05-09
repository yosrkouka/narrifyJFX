package services;

import models.Enigme;
import models.Recompense;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecompenseServices implements Crud<Recompense> {
    private static Connection conn;

    public RecompenseServices() {
        conn = MyDb.getInstance().getConn();
    }

    @Override
    public void create(Recompense r) {
        // Vérifier si l'énigme a déjà une récompense
        if (enigmeADejaRecompense(r.getEnigme().getId())) {
            System.out.println("Cette énigme a déjà une récompense.");
            return;
        }

        String sql = "INSERT INTO recompense (enigme_id, type_recompense, date_expiration) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getEnigme().getId());
            ps.setString(2, r.getTypeRecompense());
            ps.setDate(3, Date.valueOf(r.getDateExpiration()));
            ps.executeUpdate();

            // Récupérer l'ID généré
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    r.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erreur ajout: " + ex.getMessage());
        }
    }

    @Override
    public void update(Recompense r) {
        // Vérifier si l'énigme a déjà une récompense (autre que celle qu'on modifie)
        if (enigmeADejaRecompense(r.getEnigme().getId(), r.getId())) {
            System.out.println("Cette énigme a déjà une récompense.");
            return;
        }

        String sql = "UPDATE recompense SET enigme_id=?, type_recompense=?, date_expiration=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getEnigme().getId());
            ps.setString(2, r.getTypeRecompense());
            ps.setDate(3, Date.valueOf(r.getDateExpiration()));
            ps.setInt(4, r.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erreur modification: " + ex.getMessage());
        }
    }


    @Override
    public boolean delete(Recompense obj) throws Exception {
        int id = obj.getId(); // 🔧 Corriger ici : récupérer l'ID depuis l'objet
        System.out.println("Tentative de suppression de la récompense avec l'ID: " + id);

        // Vérifier d'abord si la récompense existe
        String checkSql = "SELECT COUNT(*) FROM recompense WHERE id = ?";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, id);
            ResultSet rs = checkPs.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("La récompense avec l'ID " + id + " n'existe pas.");
                return false; // On arrête ici si la récompense n'existe pas
            }
        } catch (SQLException ex) {
            System.out.println("Erreur lors de la vérification de l'existence: " + ex.getMessage());
            return false;
        }

        // Procéder à la suppression
        String deleteSql = "DELETE FROM recompense WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
            ps.setInt(1, id);
            int rowsAffected = ps.executeUpdate();
            System.out.println("Nombre de lignes affectées par la suppression: " + rowsAffected);
        } catch (SQLException ex) {
            System.out.println("Erreur lors de la suppression: " + ex.getMessage());
        }
        return true;
    }



    public Recompense recupererParId(int id) {
        String sql = "SELECT * FROM recompense WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                // Récupérer l'énigme associée
                EnigmeServices enigmeService = new EnigmeServices();
                Recompense recompense = new Recompense(
                        enigmeService.recupererParId(rs.getInt("enigme_id")),
                        rs.getString("type_recompense"),
                        rs.getDate("date_expiration").toLocalDate()
                );
                recompense.setId(rs.getInt("id"));
                return recompense;
            }
        } catch (SQLException ex) {
            System.out.println("Erreur récupération: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public List<Recompense> getAll() {
        List<Recompense> list = new ArrayList<>();
        String sql = "SELECT * FROM recompense";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            EnigmeServices enigmeService = new EnigmeServices();
            while (rs.next()) {
                int enigmeId = rs.getInt("enigme_id");
                Enigme enigme = enigmeService.recupererParId(enigmeId);
                
                if (enigme != null) {
                    Recompense r = new Recompense(
                            enigme,
                            rs.getString("type_recompense"),
                            rs.getDate("date_expiration").toLocalDate()
                    );
                    r.setId(rs.getInt("id"));
                    list.add(r);
                } else {
                    System.out.println("Attention: Énigme non trouvée pour l'ID: " + enigmeId);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erreur récupération liste: " + ex.getMessage());
        }
        return list;
    }

    // Vérifie si une énigme a déjà une récompense
    public boolean enigmeADejaRecompense(int enigmeId) {
        String sql = "SELECT COUNT(*) FROM recompense WHERE enigme_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enigmeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            System.out.println("Erreur vérification récompense: " + ex.getMessage());
        }
        return false;
    }

    // Vérifie si une énigme a déjà une récompense (en excluant une récompense spécifique)
    public boolean enigmeADejaRecompense(int enigmeId, int recompenseId) {
        String sql = "SELECT COUNT(*) FROM recompense WHERE enigme_id = ? AND id != ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enigmeId);
            ps.setInt(2, recompenseId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            System.out.println("Erreur vérification récompense: " + ex.getMessage());
        }
        return false;
    }

    // Récupère la récompense d'une énigme
    public Recompense getRecompenseByEnigmeId(int enigmeId) {
        String sql = "SELECT * FROM recompense WHERE enigme_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enigmeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                EnigmeServices enigmeService = new EnigmeServices();
                Recompense recompense = new Recompense(
                        enigmeService.recupererParId(enigmeId),
                        rs.getString("type_recompense"),
                        rs.getDate("date_expiration").toLocalDate()
                );
                recompense.setId(rs.getInt("id"));
                return recompense;
            }
        } catch (SQLException ex) {
            System.out.println("Erreur récupération récompense: " + ex.getMessage());
        }
        return null;
    }
} 