package handler;

import db.CommentDatabase;
import db.PostDatabase;
import exception.CustomException;
import model.Comment;
import model.Post;
import view.IndexView;
import webserver.auth.AuthenticationManager;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.StaticResourceUtil;
import webserver.util.UrlParser;

import java.util.List;
import java.util.Map;

import static exception.ErrorCode.POST_NOT_EXISTS;

@Handler
public class PostGetHandler extends DynamicHandler<Void> {

    private final PostDatabase postDatabase;
    private final CommentDatabase commentDatabase;

    public PostGetHandler(PostDatabase postDatabase, CommentDatabase commentDatabase) {
        this.postDatabase = postDatabase;
        this.commentDatabase = commentDatabase;
    }

    @Override
    public String getHandlingPath() {
        return "/post";
    }

    @Override
    protected Response get(Request<Void> request) {
        Map<String, String> queryString = UrlParser.getParams(request.uri());
        Long postId = Long.parseLong(queryString.get("postId"));

        Post post = postDatabase.findById(postId)
                .orElseThrow(() -> new CustomException(POST_NOT_EXISTS));

        Long postCount = postDatabase.countAll();
        List<Comment> comments = commentDatabase.findAllByPost(post);

        String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(".html");
        String content = IndexView.render(isLoggedIn(request), post, comments, postCount);
        return Response.ok(request, mimeType, content.getBytes());
    }

    private boolean isLoggedIn(Request<Void> request) {
        return AuthenticationManager.isAuthenticated(request);
    }
}
