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
import java.util.UUID;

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

        String content = new String(parts.get("content").data());

        if (!parts.containsKey("file")) {
            throw new CustomException(POST_CREATE_FAILED_EMPTY_FILE);
        }

        String fileName = parts.get("file").headers().get("content-disposition").params().get("filename");
        if (fileName == null) {
            fileName = UUID.randomUUID().toString();
        }
        if (fileName.startsWith("\"") && fileName.endsWith("\"")) {
            fileName = fileName.substring(1, fileName.length() - 1);
        }
        byte[] fileContent = parts.get("file").data();

        String filePath = STATIC_RESOURCE_PATH + "/img/" + fileName;
        FileUtil.writeFile(new File(filePath), fileContent);

        Post post = new Post(content, filePath);
        postDatabase.save(post);
        return Response.redirect(request, "/index.html").build();
    }

    private void validatePostCreateForm(Map<String, MultipartForm.Part> formData) {
        if (!formData.containsKey("content")) {
            throw new CustomException(POST_CREATE_FAILED_EMPTY_CONTENT);
        }
    }
}
