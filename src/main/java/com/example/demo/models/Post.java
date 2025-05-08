package com.example.demo.models;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class Post {
    private final IntegerProperty id;
    private final StringProperty title;
    private final StringProperty content;
    private final ObjectProperty<LocalDateTime> createdAt;
    private final StringProperty imagePath;
    private final IntegerProperty likes;
    private final IntegerProperty dislikes;
    private final DoubleProperty rating;
    private final IntegerProperty ratingCount;
    private final IntegerProperty views;

    public Post() {
        this(0, "", "", LocalDateTime.now(), "", 0, 0, 0.0, 0, 0);
    }

    public Post(int id, String title, String content, LocalDateTime createdAt, String imagePath,
                int likes, int dislikes, double rating, int ratingCount, int views) {
        this.id = new SimpleIntegerProperty(id);
        this.title = new SimpleStringProperty(title);
        this.content = new SimpleStringProperty(content);
        this.createdAt = new SimpleObjectProperty<>(createdAt);
        this.imagePath = new SimpleStringProperty(imagePath);
        this.likes = new SimpleIntegerProperty(likes);
        this.dislikes = new SimpleIntegerProperty(dislikes);
        this.rating = new SimpleDoubleProperty(rating);
        this.ratingCount = new SimpleIntegerProperty(ratingCount);
        this.views = new SimpleIntegerProperty(views);
    }

    // Getters and Setters
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getTitle() { return title.get(); }
    public void setTitle(String title) { this.title.set(title); }
    public StringProperty titleProperty() { return title; }

    public String getContent() { return content.get(); }
    public void setContent(String content) { this.content.set(content); }
    public StringProperty contentProperty() { return content; }

    public LocalDateTime getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt.set(createdAt); }
    public ObjectProperty<LocalDateTime> createdAtProperty() { return createdAt; }

    public String getImagePath() { return imagePath.get(); }
    public void setImagePath(String imagePath) { this.imagePath.set(imagePath); }
    public StringProperty imagePathProperty() { return imagePath; }

    public int getLikes() { return likes.get(); }
    public void setLikes(int likes) { this.likes.set(likes); }
    public IntegerProperty likesProperty() { return likes; }

    public int getDislikes() { return dislikes.get(); }
    public void setDislikes(int dislikes) { this.dislikes.set(dislikes); }
    public IntegerProperty dislikesProperty() { return dislikes; }

    public double getRating() { return rating.get(); }
    public void setRating(double rating) { this.rating.set(rating); }
    public DoubleProperty ratingProperty() { return rating; }

    public int getRatingCount() { return ratingCount.get(); }
    public void setRatingCount(int ratingCount) { this.ratingCount.set(ratingCount); }
    public IntegerProperty ratingCountProperty() { return ratingCount; }

    public int getViews() { return views.get(); }
    public void setViews(int views) { this.views.set(views); }
    public IntegerProperty viewsProperty() { return views; }

    @Override
    public String toString() {
        return "Post{" +
                "id=" + id.get() +
                ", title=" + title.get() +
                ", content=" + content.get() +
                ", createdAt=" + createdAt.get() +
                ", imagePath=" + imagePath.get() +
                ", likes=" + likes.get() +
                ", dislikes=" + dislikes.get() +
                ", rating=" + rating.get() +
                ", ratingCount=" + ratingCount.get() +
                ", views=" + views.get() +
                '}';
    }
}