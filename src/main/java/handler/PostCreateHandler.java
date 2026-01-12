package handler;

import db.PostDatabase;
import exception.CustomException;
import exception.ErrorCode;
import model.Post;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.HttpRequestParser;

import java.util.Map;

import static exception.ErrorCode.POST_CREATE_FAILED_EMPTY_CONTENT;

@Handler
public class PostCreateHandler extends DynamicHandler {

    private final PostDatabase postDatabase;

    public PostCreateHandler(PostDatabase postDatabase) {
        this.postDatabase = postDatabase;
    }

    @Override
    public String getHandlingPath() {
        return "/post/create";
    }

    @Override
    protected Response post(Request request) {
        Map<String, String> formData = HttpRequestParser.parseFormData(request.body());
        validatePostCreateForm(formData);
        String content = formData.get("content");
        Post post = new Post(content);
        postDatabase.save(post);
        return Response.redirect(request, "/index.html").build();
    }

    private void validatePostCreateForm(Map<String, String> formData) {
        if (!formData.containsKey("content")) {
            throw new CustomException(POST_CREATE_FAILED_EMPTY_CONTENT);
        }
    }
}
