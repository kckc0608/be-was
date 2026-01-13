package handler;

import db.PostDatabase;
import model.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import view.IndexView;
import webserver.auth.AuthenticationManager;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.FileUtil;
import webserver.util.StaticResourceUtil;

import java.io.File;
import java.util.List;

@Handler
public class HomePageHandler extends DynamicHandler<Void> {

    private static final Logger logger = LoggerFactory.getLogger(HomePageHandler.class);

    private final PostDatabase postDatabase;

    public HomePageHandler(PostDatabase postDatabase) {
        this.postDatabase = postDatabase;
    }

    @Override
    public String getHandlingPath() {
        return "/index.html";
    }

    @Override
    protected Response get(Request<Void> request) {
        logger.info("[HomePageHandler] Get HomePage with request {}", request);
        List<Post> posts = postDatabase.findAll();
        String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(".html");
        if (posts.isEmpty()) {
            // TODO : 빈 페이지 화면 보여주기
            posts.add(new Post("post가 없습니다."));
        }
        String content = IndexView.render(isLoggedIn(request), posts.get(0));
        return Response.ok(request, mimeType, content.getBytes());
    }

    private boolean isLoggedIn(Request<Void> request) {
        return AuthenticationManager.isAuthenticated(request);
    }
}
