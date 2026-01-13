package db.impl;

import db.CommentDatabase;
import model.Comment;
import model.Post;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static webserver.constant.WebServerConstant.DATABASE_HOST;
import static webserver.constant.WebServerConstant.DATABASE_PASSWORD;
import static webserver.constant.WebServerConstant.DATABASE_USER;

public class CommentH2Database implements CommentDatabase {

    @Override
    public void save(Comment comment) {
        try (Connection connection = DriverManager.getConnection(DATABASE_HOST, DATABASE_USER, DATABASE_PASSWORD)) {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO comment(content, post_id) VALUES (?, ?)
                """);
            statement.setString(1, comment.getContent());
            statement.setLong(2, comment.getPostId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public List<Comment> findAllByPost(Post post) {
        try (Connection connection = DriverManager.getConnection(DATABASE_HOST, DATABASE_USER, DATABASE_PASSWORD)) {
            PreparedStatement statement = connection.prepareStatement("""
                SELECT * 
                  FROM comment
                 WHERE comment.post_id = ?
            """);
            statement.setLong(1, post.getPostId());

            ResultSet resultSet = statement.executeQuery();
            List<Comment> comments = new ArrayList<>();
            while (resultSet.next()) {
                comments.add(convertToComment(resultSet));
            }
            return comments;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    private Comment convertToComment(ResultSet resultSet) throws SQLException {
        String content = resultSet.getString("content");
        Long postId = resultSet.getLong("post_id");
        return new Comment(content, postId);
    }
}
