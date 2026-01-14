package handler;

import db.CommentDatabase;
import model.Comment;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.HttpRequestParser;
import webserver.util.UrlParser;

import java.util.Map;

@Handler
public class CommentCreateHandler extends DynamicHandler<String> {

    private final CommentDatabase commentDatabase;

    public CommentCreateHandler(CommentDatabase commentDatabase) {
        this.commentDatabase = commentDatabase;
    }

    @Override
    public String getHandlingPath() {
        return "/comment/create";
    }

    @Override
    protected Response post(Request<String> request) {
        Map<String, String> param = UrlParser.getParams(request.uri());
        Map<String, String> formData = HttpRequestParser.parseFormData(request.body());

        Long postId = Long.parseLong(param.get("postId"));
        String content = formData.get("content");

        Comment comment = new Comment(content, postId);
        commentDatabase.save(comment);
        return Response.redirect(request, "/post?postId=" + postId).build();
    }
}
