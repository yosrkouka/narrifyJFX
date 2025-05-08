package com.example.demo.models;

import java.time.LocalDateTime;

public class Rating {
    private int id;
    private int postId;
    private int userId;
    private int value; // Rating value (1-5)
    private LocalDateTime createdAt;

    public Rating() {
        this(0, 0, 0, 0, LocalDateTime.now());
    }

    public Rating(int id, int postId, int userId, int value, LocalDateTime createdAt) {
        this.id = id;
        this.postId = postId;
        this.userId = userId;
        this.value = value;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Rating{" +
                "id=" + id +
                ", postId=" + postId +
                ", userId=" + userId +
                ", value=" + value +
                ", createdAt=" + createdAt +
                '}';
    }
} 