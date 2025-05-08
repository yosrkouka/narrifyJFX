package com.example.demo.service;

import com.example.demo.models.Post;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PostService {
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

    public boolean addPost(Post post) {
        String sql = "INSERT INTO post (title, content, created_at, image, likes, dislikes, rating, rating_count, views) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, post.getTitle());
            pstmt.setString(2, post.getContent());
            pstmt.setTimestamp(3, Timestamp.valueOf(post.getCreatedAt()));
            pstmt.setString(4, post.getImagePath());
            pstmt.setInt(5, post.getLikes());
            pstmt.setInt(6, post.getDislikes());
            pstmt.setDouble(7, post.getRating());
            pstmt.setInt(8, post.getRatingCount());
            pstmt.setInt(9, post.getViews());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        post.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding post: " + e.getMessage());
        }
        return false;
    }

    public List<Post> getAllPosts() {
        List<Post> posts = new ArrayList<>();
        String sql = "SELECT * FROM post ORDER BY created_at DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Post post = new Post(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getString("image"),
                        rs.getInt("likes"),
                        rs.getInt("dislikes"),
                        rs.getDouble("rating"),
                        rs.getInt("rating_count"),
                        rs.getInt("views")
                );
                posts.add(post);
            }
        } catch (SQLException e) {
            System.err.println("Error getting posts: " + e.getMessage());
        }
        return posts;
    }

    public List<Post> getTopRatedPosts() {
        List<Post> allPosts = getAllPosts();
        return allPosts.stream()
                .sorted(Comparator.comparingInt(Post::getLikes)
                        .thenComparingDouble(Post::getRating)
                        .reversed())
                .collect(Collectors.toList());
    }

    public boolean updatePost(Post post) {
        String sql = "UPDATE post SET title = ?, content = ?, image = ?, " +
                "likes = ?, dislikes = ?, rating = ?, rating_count = ?, views = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, post.getTitle());
            pstmt.setString(2, post.getContent());
            pstmt.setString(3, post.getImagePath());
            pstmt.setInt(4, post.getLikes());
            pstmt.setInt(5, post.getDislikes());
            pstmt.setDouble(6, post.getRating());
            pstmt.setInt(7, post.getRatingCount());
            pstmt.setInt(8, post.getViews());
            pstmt.setInt(9, post.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating post: " + e.getMessage());
        }
        return false;
    }

    public boolean deletePost(int postId) {
        String sql = "DELETE FROM post WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, postId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting post: " + e.getMessage());
        }
        return false;
    }

    public Post getPostById(int postId) {
        String sql = "SELECT * FROM post WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, postId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Post(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("content"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getString("image"),
                            rs.getInt("likes"),
                            rs.getInt("dislikes"),
                            rs.getDouble("rating"),
                            rs.getInt("rating_count"),
                            rs.getInt("views")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting post by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean likePost(int postId) {
        String sql = "UPDATE post SET likes = likes + 1 WHERE id = ?";
        return executeUpdate(sql, postId);
    }

    public boolean dislikePost(int postId) {
        String sql = "UPDATE post SET dislikes = dislikes + 1 WHERE id = ?";
        return executeUpdate(sql, postId);
    }

    public boolean ratePost(int postId, double rating) {
        String sql = "UPDATE post SET rating = ((rating * rating_count) + ?) / (rating_count + 1), " +
                "rating_count = rating_count + 1 WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, rating);
            pstmt.setInt(2, postId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error rating post: " + e.getMessage());
        }
        return false;
    }

    public boolean incrementPostViews(int postId) {
        String sql = "UPDATE post SET views = views + 1 WHERE id = ?";
        return executeUpdate(sql, postId);
    }

    public List<Post> searchPosts(String term) {
        List<Post> posts = new ArrayList<>();
        String sql = "SELECT * FROM post WHERE title LIKE ? OR content LIKE ? ORDER BY created_at DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + term + "%");
            pstmt.setString(2, "%" + term + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Post post = new Post(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("content"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getString("image"),
                            rs.getInt("likes"),
                            rs.getInt("dislikes"),
                            rs.getDouble("rating"),
                            rs.getInt("rating_count"),
                            rs.getInt("views")
                    );
                    posts.add(post);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching posts: " + e.getMessage());
        }
        return posts;
    }

    private boolean executeUpdate(String sql, int postId) {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, postId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error executing update: " + e.getMessage());
        }
        return false;
    }

    /**
     * Gets the distribution of ratings for a post.
     * This method retrieves how many ratings of each star value (1-5) a post has received.
     * 
     * @param postId The ID of the post
     * @return A map containing the count for each rating value (1-5)
     */
    public Map<Integer, Integer> getRatingDistribution(int postId) {
        Map<Integer, Integer> distribution = new HashMap<>();
        
        // Initialize all ratings with 0
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0);
        }
        
        // In a real implementation, you would query a ratings table
        // Since we don't have individual ratings stored in our current schema,
        // we'll create a mock distribution based on the post's average rating
        
        Post post = getPostById(postId);
        if (post != null && post.getRatingCount() > 0) {
            // Generate mock distribution based on the average rating
            double avgRating = post.getRating();
            int totalRatings = post.getRatingCount();
            
            // The rating closest to the average gets the most counts
            int primaryRating = (int) Math.round(avgRating);
            int primaryCount = (int) (totalRatings * 0.5); // 50% of ratings
            distribution.put(primaryRating, primaryCount);
            
            // Distribute the remaining ratings
            int remainingRatings = totalRatings - primaryCount;
            
            // If average is not a whole number, distribute between the two closest integers
            if (Math.abs(avgRating - primaryRating) > 0.1) {
                int secondaryRating = avgRating > primaryRating ? primaryRating + 1 : primaryRating - 1;
                if (secondaryRating >= 1 && secondaryRating <= 5) {
                    int secondaryCount = (int) (remainingRatings * 0.7);
                    distribution.put(secondaryRating, secondaryCount);
                    remainingRatings -= secondaryCount;
                }
            }
            
            // Distribute any remaining ratings randomly
            while (remainingRatings > 0) {
                for (int i = 1; i <= 5 && remainingRatings > 0; i++) {
                    if (i != primaryRating) {
                        distribution.put(i, distribution.get(i) + 1);
                        remainingRatings--;
                    }
                }
            }
        }
        
        return distribution;
    }
}