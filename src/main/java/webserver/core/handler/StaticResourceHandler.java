package webserver.core.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.FileUtil;
import webserver.util.StaticResourceUtil;
import webserver.util.UrlParser;

import java.io.File;

public class StaticResourceHandler extends AbstractHandler<Object> {

    private static final Logger logger = LoggerFactory.getLogger(StaticResourceHandler.class);

    @Override
    public Response get(Request<Object> request) {
        String path = UrlParser.getPath(request.uri());
        File file = StaticResourceUtil.getStaticResourceFile(path);
        String contentType = StaticResourceUtil.convertFileExtensionToMIMEType(file.getName());
        byte[] body = FileUtil.getFileContent(file);
        return Response.ok(request, contentType, body);
    }
}
