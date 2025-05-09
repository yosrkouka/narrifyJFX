package services;


import models.RatingStory;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RatingService {
    private Connection conn;
    public RatingService() {
        this.conn = MyDb.getInstance().getConn();
    }
    public List<RatingStory> getRatingsByStoryId(int storyId) {
        List<RatingStory> ratings = new ArrayList<>();
        String sql = "SELECT * FROM rating WHERE story_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, storyId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                RatingStory r = new RatingStory();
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
