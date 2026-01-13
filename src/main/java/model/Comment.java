package model;

import java.time.LocalDateTime;

public class Comment {
    private String content;
    private LocalDateTime createdAt;
    private Long postId;

    public Comment(String content, Long postId) {
        this.content = content;
        this.postId = postId;
        this.createdAt = LocalDateTime.now();
    }

    public String getContent() {
        return content;
    }

    public Long getPostId() {
        return postId;
    }
}
