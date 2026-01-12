package db;

import model.Post;
import webserver.constant.WebServerConstant;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import static webserver.constant.WebServerConstant.DATABASE_HOST;
import static webserver.constant.WebServerConstant.DATABASE_PASSWORD;
import static webserver.constant.WebServerConstant.DATABASE_USER;

public class H2PostDatabase implements PostDatabase {

    @Override
    public void save(Post post) {
        try (Connection connection = DriverManager.getConnection(DATABASE_HOST, DATABASE_USER, DATABASE_PASSWORD)) {
            PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO post(content) VALUES (?)
            """);
            statement.setString(1, post.getContent());
            statement.executeUpdate();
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

            Long postId = result.getLong("post_id");
            String content = result.getString("content");
            Post post = new Post(postId, content);

            if (result.next()) {
                throw new RuntimeException("[H2PostDatabase] there is multiple posts with id:" + id);
            }

            return Optional.of(post);
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }
}
