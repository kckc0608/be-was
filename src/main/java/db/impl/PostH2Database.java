package db.impl;

import db.PostDatabase;
import model.Post;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static webserver.constant.WebServerConstant.DATABASE_HOST;
import static webserver.constant.WebServerConstant.DATABASE_PASSWORD;
import static webserver.constant.WebServerConstant.DATABASE_USER;

public class PostH2Database implements PostDatabase {

    @Override
    public Post save(Post post) {
        try (Connection connection = DriverManager.getConnection(DATABASE_HOST, DATABASE_USER, DATABASE_PASSWORD)) {
            PreparedStatement statement;
            if (post.getPostId() == null) {
                statement = connection.prepareStatement("""
                    INSERT INTO post(content, image_url) VALUES (?, ?)
                """, Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, post.getContent());
                statement.setString(2, post.getImageUrl());
            } else {
                statement = connection.prepareStatement("""
                    UPDATE post 
                       SET content = ?,
                           image_url = ?,
                           like_count = ?
                     WHERE post_id = ?
                """);
                statement.setString(1, post.getContent());
                statement.setString(2, post.getImageUrl());
                statement.setLong(3, post.getLikeCount());
                statement.setLong(4, post.getPostId());
            }

            statement.executeUpdate();
            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return new Post(resultSet.getLong(1), post.getContent(), post.getImageUrl(), post.getLikeCount());
                }
            }
            return post;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Optional<Post> findById(Long id) {
        try (Connection connection = DriverManager.getConnection(DATABASE_HOST, DATABASE_USER, DATABASE_PASSWORD)) {
            String sql = """
                SELECT * 
                  FROM post p
                 WHERE p.post_id = ?
            """;
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setLong(1, id);
            ResultSet result = statement.executeQuery();

            if (!result.next()) {
                return Optional.empty();
            }

            Post post = convertToPost(result);

            if (result.next()) {
                throw new RuntimeException("[H2PostDatabase] there is multiple posts with id:" + id);
            }

            return Optional.of(post);
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public List<Post> findAll() {
        try (Connection connection = DriverManager.getConnection(DATABASE_HOST, DATABASE_USER, DATABASE_PASSWORD)) {
            ResultSet resultSet = connection.createStatement().executeQuery("""
                SELECT * FROM post
            """);
            List<Post> posts = new ArrayList<>();
            while (resultSet.next()) {
                posts.add(convertToPost(resultSet));
            }
            return posts;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Long countAll() {
        try (Connection connection = DriverManager.getConnection(DATABASE_HOST, DATABASE_USER, DATABASE_PASSWORD)) {
            ResultSet resultSet = connection.createStatement().executeQuery("""
                SELECT count(*) post_count FROM post
            """);

            if (resultSet.next()) {
                return resultSet.getLong("post_count");
            }
            return 0L;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    private Post convertToPost(ResultSet resultSet) throws SQLException {
        Long postId = resultSet.getLong("post_id");
        String content = resultSet.getString("content");
        String imageUrl = resultSet.getString("image_url");
        Long likeCount = resultSet.getLong("like_count");
        return new Post(postId, content, imageUrl, likeCount);
    }
}
