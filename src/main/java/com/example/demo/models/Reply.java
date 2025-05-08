package com.example.demo.models;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class Reply {
    private final IntegerProperty id;
    private final StringProperty content;
    private final ObjectProperty<LocalDateTime> createdAt;
    private final IntegerProperty authorId;  // New property

    public Reply() {
        this(0, "", LocalDateTime.now(), 0);
    }

    public Reply(int id, String content, LocalDateTime createdAt, int authorId) {
        this.id = new SimpleIntegerProperty(id);
        this.content = new SimpleStringProperty(content);
        this.createdAt = new SimpleObjectProperty<>(createdAt);
        this.authorId = new SimpleIntegerProperty(authorId);  // Initialize authorId
    }

    // Getters & Setters
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getContent() { return content.get(); }
    public void setContent(String content) { this.content.set(content); }
    public StringProperty contentProperty() { return content; }

    public LocalDateTime getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt.set(createdAt); }
    public ObjectProperty<LocalDateTime> createdAtProperty() { return createdAt; }

    public int getAuthorId() { return authorId.get(); }  // New getter
    public void setAuthorId(int authorId) { this.authorId.set(authorId); }  // New setter
    public IntegerProperty authorIdProperty() { return authorId; }  // New property getter

    @Override
    public String toString() {
        return "Reply{" +
                "id=" + id.get() +
                ", content='" + content.get() + '\'' +
                ", createdAt=" + createdAt.get() +
                ", authorId=" + authorId.get() +
                '}';
    }
}