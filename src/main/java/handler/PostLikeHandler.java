package handler;

import db.PostDatabase;
import model.Post;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.StaticResourceUtil;
import webserver.util.UrlParser;

import java.util.Map;

@Handler
public class PostLikeHandler extends DynamicHandler<Void> {

    private final PostDatabase postDatabase;

    public PostLikeHandler(PostDatabase postDatabase) {
        this.postDatabase = postDatabase;
    }

    @Override
    public String getHandlingPath() {
        // TODO : path variable 구현, 일단은 쿼리스트링으로 구현
        return "/post/like";
    }

    @Override
    protected Response post(Request<Void> request) {
        Map<String, String> queryString = UrlParser.getParams(request.uri());
        Long postId = Long.parseLong(queryString.get("postId"));
        Post post = postDatabase.findById(postId).orElseThrow(); // TODO : Exception
        post.like();
        postDatabase.save(post);

        String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(".txt");
        return Response.ok(request, mimeType, post.getLikeCount().toString().getBytes());
    }
}
