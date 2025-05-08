package com.example.demo.models;

public class Reply_Post {
    private int reply_id;
    private int post_id;

    public Reply_Post() {}

    public Reply_Post(int reply_id, int post_id) {
        this.reply_id = reply_id;
        this.post_id = post_id;
    }

    public int getReply_id() {
        return reply_id;
    }

    public void setReply_id(int reply_id) {
        this.reply_id = reply_id;
    }

    public int getPost_id() {
        return post_id;
    }

    public void setPost_id(int post_id) {
        this.post_id = post_id;
    }

    @Override
    public String toString() {
        return "Reply_Post{" +
                "reply_id=" + reply_id +
                ", post_id=" + post_id +
                '}';
    }
}
