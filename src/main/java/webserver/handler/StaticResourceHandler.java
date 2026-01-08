package webserver.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.exception.CustomException;
import webserver.exception.ErrorCode;
import webserver.model.Request;
import webserver.model.Response;
import webserver.model.StatusCode;
import webserver.util.FileUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static webserver.exception.ErrorCode.STATIC_RESOURCE_NOT_FOUND;

public class StaticResourceHandler extends AbstractHandler {

    private static final Logger logger = LoggerFactory.getLogger(StaticResourceHandler.class);
    private static final String STATIC_RESOURCE_PATH = "src/main/resources/static";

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
        File file = getStaticResource(request.uri());
        String contentType = convertFileExtensionToMIMEType(file.getName());
        byte[] body = FileUtil.getFileContent(file);
        return Response.ok(request, contentType, body);
    }

    private File getStaticResource(String resourcePath) {
        File file = new File(STATIC_RESOURCE_PATH + resourcePath);
        if (file.isDirectory()) {
            file = new File(STATIC_RESOURCE_PATH + resourcePath + "/index.html");
        }
        if (!file.exists()) {
            throw new CustomException(STATIC_RESOURCE_NOT_FOUND);
        }
        return file;
    }

    private String convertFileExtensionToMIMEType(String fileName) {
        String[] tokens = fileName.split("\\.");
        return switch(tokens[tokens.length-1]) {
            case "html" -> "text/html;charset=utf-8";
            case "js" -> "text/javascript";
            case "css" -> "text/css";
            case "svg" -> "image/svg+xml";
            case "ico" -> "image/x-icon";
            case "png" -> "image/png";
            case "jpg" -> "image/jpeg";
            default -> "text/plain";
        };
    }
}
