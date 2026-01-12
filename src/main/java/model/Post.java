package model;

public class Post {
    private Long postId;
    private String content;

    public Post(String content) {
        this.content = content;
    }

    public Post(Long postId, String content) {
        this.postId = postId;
        this.content = content;
    }

    public Long getPostId() {
        return postId;
    }

    public String getContent() {
        return content;
    }
}
