package services;

import models.Enigme;
import models.Story;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import models.Chapter;

public class StoryService implements Crud<Story> {
    private static Connection conn;

    public StoryService() {
        this.conn = MyDb.getInstance().getConn();
    }
    public static Enigme getEnigmeByStoryId(int storyId) {
        Enigme enigme = null;
        String query = "SELECT * FROM enigme WHERE storyid = ?"; // Adapte au nom de ta colonne

        try (PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, storyId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                enigme = new Enigme();
                enigme.setId(rs.getInt("id"));
                enigme.setReponseC(rs.getString("reponseC"));
                enigme.setDescription(rs.getString("description"));
                enigme.setStoryId(rs.getInt("storyid"));
                enigme.setPoints(rs.getInt("points"));
                enigme.setDifficulte(rs.getString("difficulte"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enigme;
    }

    @Override
    public void create(Story story) throws SQLException {
        String sql = "INSERT INTO story (title, author, description, cover_photo, publish_date, status, genre, likes, dislikes, creator_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillPreparedStatement(stmt, story);
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    story.setId((int) generatedKeys.getLong(1));
                }
            }
        }
    }

    @Override
    public void update(Story story) throws SQLException {
        String sql = "UPDATE story SET title = ?, author = ?, description = ?, cover_photo = ?, publish_date = ?, " +
                "status = ?, genre = ?, likes = ?, dislikes = ?, creator_id = ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            fillPreparedStatement(stmt, story);
            stmt.setLong(11, story.getId());
            stmt.executeUpdate();
        }
    }

    @Override
    public boolean delete(Story story) throws SQLException {
        String deleteRatings = "DELETE FROM rating WHERE story_id = ?";
        try (PreparedStatement stmt1 = conn.prepareStatement(deleteRatings)) {
            stmt1.setLong(1, story.getId());
            stmt1.executeUpdate();
        }
        String sql = "DELETE FROM story WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, story.getId());
            stmt.executeUpdate();
        }
        return false;
    }

    @Override
    public List<Story> getAll() throws SQLException {
        List<Story> stories = new ArrayList<>();
        String sql = "SELECT * FROM story";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stories.add(mapResultSetToStory(rs));
            }
        }
        return stories;
    }

    public List<Story> getByStatus(String status) throws SQLException {
        List<Story> stories = new ArrayList<>();
        String sql = "SELECT * FROM story WHERE status = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    stories.add(mapResultSetToStory(rs));
                }
            }
        }
        return stories;
    }

    // Helper method to reduce repetition
    private void fillPreparedStatement(PreparedStatement stmt, Story story) throws SQLException {
        stmt.setString(1, story.getTitle());
        stmt.setString(2, story.getAuthor());
        stmt.setString(3, story.getDescription());
        stmt.setString(4, story.getCoverPhoto());
        stmt.setDate(5, new java.sql.Date(story.getPublishDate().getTime()));
        stmt.setString(6, story.getStatus());
        stmt.setString(7, story.getGenre());
        stmt.setInt(8, story.getLikes());
        stmt.setInt(9, story.getDislikes());

        // Handle foreign keys
        if (story.getCreator() != null)
            stmt.setLong(10, story.getCreator().getId());
        else
            stmt.setNull(10, Types.BIGINT);


    }

    // Converts ResultSet row to a Story object
    private Story mapResultSetToStory(ResultSet rs) throws SQLException {
        Story story = new Story();
        story.setId((int) rs.getLong("id"));
        story.setTitle(rs.getString("title"));
        story.setAuthor(rs.getString("author"));
        story.setDescription(rs.getString("description"));
        story.setCoverPhoto(rs.getString("cover_photo"));
        story.setPublishDate(rs.getDate("publish_date"));
        story.setStatus(rs.getString("status"));
        story.setGenre(rs.getString("genre"));
        story.setLikes(rs.getInt("likes"));
        story.setDislikes(rs.getInt("dislikes"));

     /*   // Foreign keys: Creator and Enigme (IDs only for now)
        long creatorId = rs.getLong("creator_id");
        if (!rs.wasNull()) {
            User creator = new User();
            creator.setId((int) creatorId); // Assuming your User uses int
            story.setCreator(creator);
        }



*/
        RatingService serve = new RatingService();
        story.setRatings(serve.getRatingsByStoryId(story.getId()));
        return story;
    }
    public Story getStoryById(int storyId) {
        Story story = null;
        String sql = "SELECT * FROM story WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, storyId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setDescription(rs.getString("description"));
                story.setCoverPhoto(rs.getString("cover_photo"));

                // Add other fields as needed

                // Optionally, fetch chapters too
                ChapterService chapterService = new ChapterService();
                List<Chapter> chapters = chapterService.getChaptersByStory(story);
                story.setChapters(chapters);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return story;
    }


    public void setRating(Story currentStory, int rating, int userId) throws SQLException {
        String sql= "INSERT INTO rating (story_id, user_id, score) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentStory.getId());
            ps.setInt(2, userId);
            ps.setInt(3, rating);
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }


    }
}
