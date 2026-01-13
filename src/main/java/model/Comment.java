package model;

import java.time.LocalDateTime;

public class Comment {
    private String content;
    private LocalDateTime createdAt;
    private Long postId;

    public Comment(String content) {
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
