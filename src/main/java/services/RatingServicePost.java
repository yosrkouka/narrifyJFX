package services;

import models.RatingPost;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RatingServicePost {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/narrify";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
    
    /**
     * Creates a rating table if it doesn't exist
     */
    public void createRatingTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS ratingPost (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "post_id INT NOT NULL, " +
                "user_id INT NOT NULL, " +
                "value INT NOT NULL CHECK (value BETWEEN 1 AND 5), " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "CONSTRAINT unique_user_post_rating UNIQUE (user_id, post_id), " +
                "FOREIGN KEY (post_id) REFERENCES post(id) ON DELETE CASCADE" +
                ")";
                
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Rating table created or already exists");
        } catch (SQLException e) {
            System.err.println("Error creating rating table: " + e.getMessage());
        }
    }

    /**
     * Add or update a rating for a post by a user
     * @param postId The post ID
     * @param userId The user ID
     * @param value The rating value (1-5)
     * @return true if successful, false otherwise
     */
    public boolean ratePost(int postId, int userId, int value) {
        // Make sure value is between 1 and 5
        if (value < 1 || value > 5) {
            return false;
        }
        
        // Check if the user already rated this post
        RatingPost existingRating = getRatingByUserAndPost(userId, postId);
        if (existingRating != null) {
            return updateRating(existingRating.getId(), value);
        } else {
            return addRating(postId, userId, value);
        }
    }
    
    /**
     * Add a new rating
     */
    private boolean addRating(int postId, int userId, int value) {
        String sql = "INSERT INTO ratingPost (post_id, user_id, value, created_at) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, postId);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, value);
            pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            
            int affectedRows = pstmt.executeUpdate();
            
            // Update the post's average rating
            if (affectedRows > 0) {
                updatePostAverageRating(postId, conn);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding rating: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Update an existing rating
     */
    private boolean updateRating(int ratingId, int newValue) {
        String sql = "UPDATE ratingPost SET value = ?, created_at = ? WHERE id = ?";
        int postId = -1;
        
        try (Connection conn = getConnection()) {
            // First get the post_id for this rating
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT post_id FROM rating WHERE id = ?")) {
                pstmt.setInt(1, ratingId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    postId = rs.getInt("post_id");
                } else {
                    return false;
                }
            }
            
            // Then update the rating
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newValue);
                pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                pstmt.setInt(3, ratingId);
                
                int affectedRows = pstmt.executeUpdate();
                
                // Update the post's average rating
                if (affectedRows > 0 && postId > 0) {
                    updatePostAverageRating(postId, conn);
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error updating rating: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Update a post's average rating and rating count
     */
    private void updatePostAverageRating(int postId, Connection conn) throws SQLException {
        String sql = "UPDATE post SET " +
                "rating = (SELECT AVG(value) FROM ratingPost WHERE post_id = ?), " +
                "rating_count = (SELECT COUNT(*) FROM ratingPost WHERE post_id = ?) " +
                "WHERE id = ?";
                
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.setInt(2, postId);
            pstmt.setInt(3, postId);
            pstmt.executeUpdate();
        }
    }
    
    /**
     * Get a rating by user and post
     */
    public RatingPost getRatingByUserAndPost(int userId, int postId) {
        String sql = "SELECT * FROM ratingPost WHERE user_id = ? AND post_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setInt(1, userId);
            pstmt.setInt(2, postId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new RatingPost(
                        rs.getInt("id"),
                        rs.getInt("post_id"),
                        rs.getInt("user_id"),
                        rs.getInt("value"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting rating: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all ratings for a post
     */
    public List<RatingPost> getRatingsByPostId(int postId) {
        List<RatingPost> ratings = new ArrayList<>();
        String sql = "SELECT * FROM ratingPost WHERE post_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setInt(1, postId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ratings.add(new RatingPost(
                        rs.getInt("id"),
                        rs.getInt("post_id"),
                        rs.getInt("user_id"),
                        rs.getInt("value"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting ratings: " + e.getMessage());
        }
        return ratings;
    }
    
    /**
     * Get the rating distribution for a post
     * @param postId The post ID
     * @return A map with rating values (1-5) as keys and counts as values
     */
    public Map<Integer, Integer> getRatingDistribution(int postId) {
        Map<Integer, Integer> distribution = new HashMap<>();
        
        // Initialize all ratings with 0
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0);
        }
        
        String sql = "SELECT value, COUNT(*) as count FROM ratingPost WHERE post_id = ? GROUP BY value";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setInt(1, postId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int value = rs.getInt("value");
                    int count = rs.getInt("count");
                    distribution.put(value, count);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting rating distribution: " + e.getMessage());
        }
        
        return distribution;
    }
    
    /**
     * Get the user's current rating for a post
     * @param postId The post ID
     * @param userId The user ID
     * @return The rating value (1-5) or 0 if not rated
     */
    public int getUserRatingForPost(int postId, int userId) {
        RatingPost rating = getRatingByUserAndPost(userId, postId);
        return rating != null ? rating.getValue() : 0;
    }
} 