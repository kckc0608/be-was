package handler.post;

import db.PostDatabase;
import model.Post;
import view.IndexView;
import webserver.auth.AuthenticationManager;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.StaticResourceUtil;
import webserver.util.UrlParser;

import java.util.Map;

@Handler
public class PostGetHandler extends DynamicHandler<Void> {

    private final PostDatabase postDatabase;

    public PostGetHandler(PostDatabase postDatabase) {
        this.postDatabase = postDatabase;
    }

    @Override
    public String getHandlingPath() {
        return "/post";
    }

    @Override
    protected Response get(Request<Void> request) {
        Map<String, String> queryString = UrlParser.getParams(request.uri());
        Long postId = Long.parseLong(queryString.get("postId"));
        Post post = postDatabase.findById(postId).orElseThrow(); // TODO : exception

        String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(".html");
        String content = IndexView.render(isLoggedIn(request), post);
        return Response.ok(request, mimeType, content.getBytes());
    }

    private boolean isLoggedIn(Request<Void> request) {
        return AuthenticationManager.isAuthenticated(request);
    }
}
