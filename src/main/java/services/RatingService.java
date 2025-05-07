package services;


import models.Rating;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RatingService {
    private Connection conn;
    public RatingService() {
        this.conn = MyDb.getInstance().getConn();
    }
    public List<Rating> getRatingsByStoryId(int storyId) {
        List<Rating> ratings = new ArrayList<>();
        String sql = "SELECT * FROM rating WHERE story_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, storyId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Rating r = new Rating();
                r.setId(rs.getInt("id"));
                r.setScore(rs.getInt("score"));
                // you can also set user_id if needed
                ratings.add(r);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ratings;
    }
}
