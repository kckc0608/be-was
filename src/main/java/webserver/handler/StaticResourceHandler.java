package webserver.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.RequestHandler;
import webserver.model.RequestHeader;
import webserver.model.Response;
import webserver.model.ResponseHeader;
import webserver.model.StatusCode;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class StaticResourceHandler implements Handler {

    private static final Logger logger = LoggerFactory.getLogger(RequestHandler.class);

    private static StaticResourceHandler instance;

    private StaticResourceHandler() {}

    public static StaticResourceHandler getInstance() {
        if (instance == null) {
            instance = new StaticResourceHandler();
        }
        return instance;
    }

    @Override
    public Response handle(RequestHeader requestHeader) {
        String httpVersion = requestHeader.requestLine().httpVersion();
        StatusCode statusCode = StatusCode.OK;
        Map<String, String> headers = new HashMap<>();
        byte[] body = getStaticResource(requestHeader.requestLine().uri());

        String contentType = convertFileExtensionToMIMEType(requestHeader.requestLine().uri());
        headers.put("Content-Type", contentType);
        headers.put("Content-Length", body.length + "");
        ResponseHeader responseHeader = new ResponseHeader(httpVersion, statusCode, headers);
        return new Response(responseHeader, body);
    }

    private byte[] getStaticResource(String resourcePath) {
        File file = new File("src/main/resources/static" + resourcePath);
        try (FileInputStream fis = new FileInputStream(file)) {
            return fis.readAllBytes();
        } catch (IOException e) {
            logger.error(e.getMessage());
            return "static resources not found".getBytes();
        }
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
