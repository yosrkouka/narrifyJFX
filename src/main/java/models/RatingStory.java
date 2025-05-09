package models;
import jakarta.persistence.*;
public class RatingStory {

    @ManyToOne
    @JoinColumn(name = "story_id")
    private Story story;

    private int id;

    private int user_id;
    private int score;

    public Story getStory() {
        return story;
    }

    public void setStory(Story story) {
        this.story = story;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
