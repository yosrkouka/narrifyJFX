package services;

import models.Chapter;
import models.Story;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChapterService implements Crud<Chapter> {
    private Connection conn;

    public ChapterService() {
        this.conn = MyDb.getInstance().getConn();
    }

    @Override
    public void create(Chapter chapter) throws SQLException {
        String sql = "INSERT INTO chapter (tag, content, locked, story_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillPreparedStatement(stmt, chapter);
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    chapter.setId(generatedKeys.getLong(1));
                }
            }
        }
    }

    @Override
    public void update(Chapter chapter) throws SQLException {
        String sql = "UPDATE chapter SET tag = ?, content = ?, locked = ?, story_id = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            fillPreparedStatement(stmt, chapter);
            stmt.setLong(5, chapter.getId());
            stmt.executeUpdate();
        }
    }

    @Override
    public boolean delete(Chapter chapter) throws SQLException {
        String sql = "DELETE FROM chapter WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, chapter.getId());
            stmt.executeUpdate();
        }
        return false;
    }

    @Override
    public List<Chapter> getAll() throws SQLException {
        List<Chapter> chapters = new ArrayList<>();
        String sql = "SELECT * FROM chapter";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                chapters.add(mapResultSetToChapter(rs));
            }
        }
        return chapters;
    }

    public List<Chapter> getByStoryId(long storyId) throws SQLException {
        List<Chapter> chapters = new ArrayList<>();
        String sql = "SELECT * FROM chapter WHERE story_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, storyId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    chapters.add(mapResultSetToChapter(rs));
                }
            }
        }
        return chapters;
    }

    private void fillPreparedStatement(PreparedStatement stmt, Chapter chapter) throws SQLException {
        stmt.setString(1, chapter.getTag());
        stmt.setString(2, chapter.getContent());
        stmt.setBoolean(3, chapter.isLocked());
        if (chapter.getStory() != null) {
            stmt.setLong(4, chapter.getStory().getId());
        } else {
            stmt.setNull(4, Types.BIGINT);
        }
    }

    private Chapter mapResultSetToChapter(ResultSet rs) throws SQLException {
        Chapter chapter = new Chapter();
        chapter.setId(rs.getLong("id"));
        chapter.setTag(rs.getString("tag"));
        chapter.setContent(rs.getString("content"));
        chapter.setLocked(rs.getBoolean("locked"));

        long storyId = rs.getLong("story_id");
        if (!rs.wasNull()) {
            Story story = new Story();
            story.setId((int) storyId);
            chapter.setStory(story);
        }

        return chapter;
    }

    public List<Chapter> getChaptersByStory(Story story) {
        List<Chapter> chapters = new ArrayList<>();
        String query = "SELECT * FROM chapter WHERE story_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            // Set the story ID parameter
            stmt.setInt(1, story.getId()); // Assuming 'getId' gives the story ID

            // Execute the query and process the result set
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // Create a Chapter object for each row
                    Chapter chapter = new Chapter();
                    chapter.setId((long) rs.getInt("id"));
                    chapter.setTag(rs.getString("tag"));
                    chapter.setContent(rs.getString("content"));
                    chapter.setStory(story);  // Link the chapter to the story

                    // Add the chapter to the list
                    chapters.add(chapter);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return chapters;
    }
    public Chapter getChapterById(int chapterId) {
        Chapter chapter = null;
        String sql = "SELECT * FROM chapter WHERE id = ?";
        StoryService storyService = new StoryService();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, chapterId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                chapter = new Chapter();
                chapter.setId((long) rs.getInt("id"));
                chapter.setTag(rs.getString("tag"));
                chapter.setContent(rs.getString("content"));
                int storyId = rs.getInt("story_id");
                Story story = storyService.getStoryById(storyId); // You must have this method implemented
                chapter.setStory(story);

                // Add other fields as needed
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return chapter;
    }

}
