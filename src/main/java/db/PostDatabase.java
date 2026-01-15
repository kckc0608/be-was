package db;

import model.Post;

import java.util.List;
import java.util.Optional;

public interface PostDatabase {
    void save(Post post);
    Optional<Post> findById(Long id);
    List<Post> findAll();
    Long countAll();
}
