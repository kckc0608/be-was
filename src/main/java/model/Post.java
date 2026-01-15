package model;

import java.time.LocalDateTime;

public class Post {
    private Long postId;
    private String content;
    private Long likeCount; // TODO : 동시성 처리
    private String imageUrl;

    private LocalDateTime createdAt;

    public Post(String content, String imageUrl) {
        this.content = content;
        this.imageUrl = imageUrl;
        this.createdAt = LocalDateTime.now();
    }

    public Post(Long postId, String content, String imageUrl, Long likeCount) {
        this.postId = postId;
        this.content = content;
        this.imageUrl = imageUrl;
        this.likeCount = likeCount;
    }

    public void like() {
        this.likeCount++;
    }

    /**
     * 조회 메서드
     */
    public Long getPostId() {
        return postId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
