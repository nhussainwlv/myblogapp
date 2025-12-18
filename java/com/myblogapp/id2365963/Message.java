package com.myblogapp.id2365963;

import java.io.Serializable;

public class Message implements Serializable {
    private long id;
    private String title;
    private String content;
    private String imagePath;
    private long timestamp;
    private String tags;

    // Default constructor
    public Message() {
        this.timestamp = System.currentTimeMillis();
    }

    // Constructor with parameters
    public Message(String title, String content, String imagePath, String tags) {
        this.title = title;
        this.content = content;
        this.imagePath = imagePath;
        this.tags = tags;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", imagePath='" + imagePath + '\'' +
                ", timestamp=" + timestamp +
                ", tags='" + tags + '\'' +
                '}';
    }
}