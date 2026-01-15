package handler;

import db.PostDatabase;
import exception.CustomException;
import model.Post;
import util.FileUtil;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.MultipartForm;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;

import java.io.File;
import java.util.Map;

import static exception.ErrorCode.POST_CREATE_FAILED_EMPTY_CONTENT;
import static exception.ErrorCode.POST_CREATE_FAILED_EMPTY_FILE;
import static webserver.constant.WebServerConstant.STATIC_RESOURCE_PATH;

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

        String content = getContent(parts);
        String fileName = parts.get("file").fileName();
        byte[] fileContent = parts.get("file").data();

        String filePath = "/img/" + fileName;
        FileUtil.writeFile(new File(STATIC_RESOURCE_PATH + filePath), fileContent);

        Post post = postDatabase.save(new Post(content, filePath));

        return Response.redirect(request, "/post?postId=" + post.getPostId()).build();
    }

    private void validatePostCreateForm(Map<String, MultipartForm.Part> parts) {
        if (!parts.containsKey("file") || parts.get("file").data() == null || parts.get("file").data().length == 0) {
            throw new CustomException(POST_CREATE_FAILED_EMPTY_FILE);
        }
    }

    private String getContent(Map<String, MultipartForm.Part> parts) {
        if (parts.containsKey("content")) {
            return new String(parts.get("content").data());
        }
        return "";
    }
}
