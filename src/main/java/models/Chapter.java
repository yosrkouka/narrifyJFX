package models;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
public class Chapter {

        private String onlineId;
        private Long id;

        private String tag;  // This will be the version, e.g., 'A', 'B', etc.

        private String content;

        // Many-to-many relationship for chapter choices

        private List<Chapter> choices = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "story_id")
    private Story story;



    private boolean locked = true;

        // Constructors
        public Chapter() {
        }

    public String getOnlineId() {
        return onlineId;
    }

    public void setOnlineId(String onlineId) {
        this.onlineId = onlineId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<Chapter> getChoices() {
        return choices;
    }

    public void setChoices(List<Chapter> choices) {
        this.choices = choices;
    }

    public Story getStory() {
        return story;
    }

    public void setStory(Story story) {
        this.story = story;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
