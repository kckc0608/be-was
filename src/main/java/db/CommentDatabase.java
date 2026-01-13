package db;

import model.Comment;
import model.Post;

import java.util.List;

public interface CommentDatabase {
    void save(Comment post);
    List<Comment> findAllByPost(Post post);
}
