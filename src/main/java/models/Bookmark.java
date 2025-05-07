package models;

public class Bookmark {
    private int id;
    private int userId;
    private int storyId;
    private int chapterId;

    public Bookmark() {}

    public Bookmark(int userId, int storyId, int chapterId) {
        this.userId = userId;
        this.storyId = storyId;
        this.chapterId = chapterId;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getStoryId() { return storyId; }
    public void setStoryId(int storyId) { this.storyId = storyId; }

    public int getChapterId() { return chapterId; }
    public void setChapterId(int chapterId) { this.chapterId = chapterId; }
}
