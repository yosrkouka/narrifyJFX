package services;

import models.Story;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StoryServices implements Crud<Story> {
    private static Connection conn;

    public StoryServices() {
        conn = MyDb.getInstance().getConn();
    }

    @Override
    public void ajouter(Story story) {
        String sql = "INSERT INTO story (title, author, description, cover_photo, publish_date, status, genre, creator_id, likes, dislikes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, story.getTitle());
            ps.setString(2, story.getAuthor());
            ps.setString(3, story.getDescription());
            ps.setString(4, story.getCover_photo());
            ps.setDate(5, new java.sql.Date(story.getPublish_date().getTime()));
            ps.setString(6, story.getStatus());
            ps.setString(7, story.getGenre());
            ps.setInt(8, story.getCreatorId());
            ps.setInt(9, story.getLikes());
            ps.setInt(10, story.getDislikes());
            
            ps.executeUpdate();
            
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    story.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erreur ajout: " + ex.getMessage());
        }
    }

    @Override
    public void modifier(Story story) {
        String sql = "UPDATE story SET title=?, author=?, description=?, cover_photo=?, publish_date=?, status=?, genre=?, creator_id=?, likes=?, dislikes=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, story.getTitle());
            ps.setString(2, story.getAuthor());
            ps.setString(3, story.getDescription());
            ps.setString(4, story.getCover_photo());
            ps.setDate(5, new java.sql.Date(story.getPublish_date().getTime()));
            ps.setString(6, story.getStatus());
            ps.setString(7, story.getGenre());
            ps.setInt(8, story.getCreatorId());
            ps.setInt(9, story.getLikes());
            ps.setInt(10, story.getDislikes());
            ps.setInt(11, story.getId());
            
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erreur modification: " + ex.getMessage());
        }
    }

    @Override
    public boolean supprimer(int id) {
        String sql = "DELETE FROM story WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.out.println("Erreur suppression: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public Story recupererParId(int id) {
        String sql = "SELECT * FROM story WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Story story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setAuthor(rs.getString("author"));
                story.setDescription(rs.getString("description"));
                story.setCover_photo(rs.getString("cover_photo"));
                story.setPublish_date(rs.getDate("publish_date"));
                story.setStatus(rs.getString("status"));
                story.setGenre(rs.getString("genre"));
                story.setCreatorId(rs.getInt("creator_id"));
                story.setLikes(rs.getInt("likes"));
                story.setDislikes(rs.getInt("dislikes"));
                return story;
            }
        } catch (SQLException ex) {
            System.out.println("Erreur récupération: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public List<Story> recupererTout() {
        List<Story> list = new ArrayList<>();
        String sql = "SELECT * FROM story";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Story story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setAuthor(rs.getString("author"));
                story.setDescription(rs.getString("description"));
                story.setCover_photo(rs.getString("cover_photo"));
                story.setPublish_date(rs.getDate("publish_date"));
                story.setStatus(rs.getString("status"));
                story.setGenre(rs.getString("genre"));
                story.setCreatorId(rs.getInt("creator_id"));
                story.setLikes(rs.getInt("likes"));
                story.setDislikes(rs.getInt("dislikes"));
                list.add(story);
            }
        } catch (SQLException ex) {
            System.out.println("Erreur récupération liste: " + ex.getMessage());
        }
        return list;
    }
} 