package webserver.core.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.FileUtil;
import webserver.util.StaticResourceUtil;

import java.io.File;

public class StaticResourceHandler extends AbstractHandler {

    private static final Logger logger = LoggerFactory.getLogger(StaticResourceHandler.class);

    private static StaticResourceHandler instance;

    private StaticResourceHandler() {}

    public static StaticResourceHandler getInstance() {
        if (instance == null) {
            instance = new StaticResourceHandler();
        }
        return instance;
    }

    @Override
    public Response get(Request request) {
        File file = StaticResourceUtil.getStaticResource(request.uri());
        String contentType = StaticResourceUtil.convertFileExtensionToMIMEType(file.getName());
        byte[] body = FileUtil.getFileContent(file);
        return Response.ok(request, contentType, body);
    }
}
