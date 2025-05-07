package services;

import models.Bookmark;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookmarkService {
    private final Connection conn;
    private boolean isBookmarked = false;

    public BookmarkService() {
        conn = MyDb.getInstance().getConn();
    }

    public void saveBookmark(Bookmark bookmark) throws SQLException {
        String sql = "INSERT INTO bookmark (user_id, story_id, chapter_id) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE chapter_id = VALUES(chapter_id)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookmark.getUserId());
            stmt.setInt(2, bookmark.getStoryId());
            stmt.setInt(3, bookmark.getChapterId());
            stmt.executeUpdate();
        }
    }

    public int getLastReadChapterId(int userId, int storyId) throws SQLException {
        String sql = "SELECT chapter_id FROM bookmark WHERE user_id = ? AND story_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, storyId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("chapter_id");
            }
        }
        return -1; // not found
    }

    public boolean isBookmarked(int userId, int storyId, int chapterId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookmark WHERE user_id = ? AND story_id = ? AND chapter_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, storyId);
            stmt.setInt(3, chapterId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }
    public void removeBookmark(int userId, int storyId, int chapterId) throws SQLException {
        String sql = "DELETE FROM bookmark WHERE user_id = ? AND story_id = ? AND chapter_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, storyId);
            stmt.setInt(3, chapterId);
            stmt.executeUpdate();
        }
    }
    public List<Bookmark> getBookmarksByUserId(int userId) {
        List<Bookmark> bookmarks = new ArrayList<>();
        String sql = "SELECT * FROM bookmark WHERE user_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Bookmark bookmark = new Bookmark();
                bookmark.setId(rs.getInt("id"));
                bookmark.setUserId(rs.getInt("user_id"));
                bookmark.setStoryId(rs.getInt("story_id"));     // ✅ Get story_id
                bookmark.setChapterId(rs.getInt("chapter_id")); // ✅ Get chapter_id

                bookmarks.add(bookmark);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookmarks;
    }




    public Bookmark getBookmarkByStoryId(int storyId) {
        Bookmark bookmark = null;

        String sql = "SELECT * FROM bookmark WHERE story_id = ? LIMIT 1"; // Adjust column names if needed

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, storyId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                bookmark = new Bookmark();
                bookmark.setId(rs.getInt("id")); // assuming your table has an ID column
                bookmark.setStoryId(rs.getInt("story_id"));
                bookmark.setChapterId(rs.getInt("chapter_id"));
                // add other fields if needed
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookmark;
    }

}
