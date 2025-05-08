package com.example.demo.service;

import com.example.demo.models.Reply;
import com.example.demo.models.Reply_Post;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReplyService {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/narrify";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // Initialize database connection
    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // Create a new reply and its association with a post
    public boolean createReply(int postId, String content, int authorId) {
        Connection conn = null;
        PreparedStatement replyStmt = null;
        PreparedStatement replyPostStmt = null;
        ResultSet generatedKeys = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Start transaction

            // First insert the reply
            String replySql = "INSERT INTO reply (content, created_at, author_id) VALUES (?, ?, ?)";
            replyStmt = conn.prepareStatement(replySql, Statement.RETURN_GENERATED_KEYS);
            replyStmt.setString(1, content);
            replyStmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            replyStmt.setInt(3, authorId);

            int affectedRows = replyStmt.executeUpdate();
            if (affectedRows == 0) {
                conn.rollback();
                return false;
            }

            // Get the generated reply ID
            int replyId;
            generatedKeys = replyStmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                replyId = generatedKeys.getInt(1);
            } else {
                conn.rollback();
                return false;
            }

            // Then create the reply-post association
            String replyPostSql = "INSERT INTO reply_post (reply_id, post_id) VALUES (?, ?)";
            replyPostStmt = conn.prepareStatement(replyPostSql);
            replyPostStmt.setInt(1, replyId);
            replyPostStmt.setInt(2, postId);

            affectedRows = replyPostStmt.executeUpdate();
            if (affectedRows == 0) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error during rollback: " + ex.getMessage());
                }
            }
            System.err.println("Error creating reply: " + e.getMessage());
            return false;
        } finally {
            try {
                if (generatedKeys != null) generatedKeys.close();
                if (replyStmt != null) replyStmt.close();
                if (replyPostStmt != null) replyPostStmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    // Get a reply by ID
    public Reply getReplyById(int replyId) {
        String sql = "SELECT * FROM reply WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, replyId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Reply(
                            rs.getInt("id"),
                            rs.getString("content"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getInt("author_id")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting reply by ID: " + e.getMessage());
        }
        return null;
    }

    // Get all replies for a specific post
    public List<Reply> getRepliesByPostId(int postId) {
        List<Reply> replies = new ArrayList<>();
        String sql = "SELECT r.* FROM reply r " +
                "JOIN reply_post rp ON r.id = rp.reply_id " +
                "WHERE rp.post_id = ? " +
                "ORDER BY r.created_at DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, postId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    replies.add(new Reply(
                            rs.getInt("id"),
                            rs.getString("content"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getInt("author_id")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting replies by post ID: " + e.getMessage());
        }
        return replies;
    }

    // Update a reply's content
    public boolean updateReply(int replyId, String newContent) {
        String sql = "UPDATE reply SET content = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newContent);
            pstmt.setInt(2, replyId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reply: " + e.getMessage());
        }
        return false;
    }

    // Delete a reply and its associations
    public boolean deleteReply(int replyId) {
        Connection conn = null;
        PreparedStatement deleteReplyPostStmt = null;
        PreparedStatement deleteReplyStmt = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Start transaction

            // First delete from reply_post
            String deleteReplyPostSql = "DELETE FROM reply_post WHERE reply_id = ?";
            deleteReplyPostStmt = conn.prepareStatement(deleteReplyPostSql);
            deleteReplyPostStmt.setInt(1, replyId);
            deleteReplyPostStmt.executeUpdate();

            // Then delete from reply
            String deleteReplySql = "DELETE FROM reply WHERE id = ?";
            deleteReplyStmt = conn.prepareStatement(deleteReplySql);
            deleteReplyStmt.setInt(1, replyId);
            int affectedRows = deleteReplyStmt.executeUpdate();

            if (affectedRows > 0) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error during rollback: " + ex.getMessage());
                }
            }
            System.err.println("Error deleting reply: " + e.getMessage());
            return false;
        } finally {
            try {
                if (deleteReplyPostStmt != null) deleteReplyPostStmt.close();
                if (deleteReplyStmt != null) deleteReplyStmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    // Get all replies (for admin purposes)
    public List<Reply> getAllReplies() {
        List<Reply> replies = new ArrayList<>();
        String sql = "SELECT * FROM reply ORDER BY created_at DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                replies.add(new Reply(
                        rs.getInt("id"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getInt("author_id")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all replies: " + e.getMessage());
        }
        return replies;
    }

    // Get the post ID associated with a reply
    public Integer getPostIdForReply(int replyId) {
        String sql = "SELECT post_id FROM reply_post WHERE reply_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, replyId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("post_id");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting post ID for reply: " + e.getMessage());
        }
        return null;
    }

    // Get replies by author ID
    public List<Reply> getRepliesByAuthorId(int authorId) {
        List<Reply> replies = new ArrayList<>();
        String sql = "SELECT * FROM reply WHERE author_id = ? ORDER BY created_at DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, authorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    replies.add(new Reply(
                            rs.getInt("id"),
                            rs.getString("content"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getInt("author_id")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting replies by author ID: " + e.getMessage());
        }
        return replies;
    }
}