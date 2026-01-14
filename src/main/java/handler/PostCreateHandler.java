package handler;

import db.PostDatabase;
import exception.CustomException;
import model.Post;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.MultipartForm;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.HttpRequestParser;

import java.util.Map;

import static exception.ErrorCode.POST_CREATE_FAILED_EMPTY_CONTENT;

@Handler
public class PostCreateHandler extends DynamicHandler<MultipartForm> {

    private final PostDatabase postDatabase;

    public PostCreateHandler(PostDatabase postDatabase) {
        this.postDatabase = postDatabase;
    }

    @Override
    public String getHandlingPath() {
        return "/post/create";
    }

    @Override
    protected Response post(Request<MultipartForm> request) {
        Map<String, MultipartForm.Part> parts = request.body().parts();

        validatePostCreateForm(parts);

        String content = new String(parts.get("content").data());

        Post post = new Post(content);
        postDatabase.save(post);
        return Response.redirect(request, "/index.html").build();
    }

    private void validatePostCreateForm(Map<String, MultipartForm.Part> formData) {
        if (!formData.containsKey("content")) {
            throw new CustomException(POST_CREATE_FAILED_EMPTY_CONTENT);
        }
    }
}
