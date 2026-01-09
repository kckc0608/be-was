package webserver.util;

import exception.CustomException;

import java.io.File;

import static exception.ErrorCode.STATIC_RESOURCE_NOT_FOUND;
import static webserver.constant.WebServerConstant.STATIC_RESOURCE_PATH;

public class StaticResourceUtil {

    public static File getStaticResourceFile(String resourcePath) {
        File file = new File(STATIC_RESOURCE_PATH + resourcePath);
        if (file.isDirectory()) {
            file = new File(STATIC_RESOURCE_PATH + resourcePath + "/index.html");
        }
        if (!file.exists()) {
            throw new CustomException(STATIC_RESOURCE_NOT_FOUND);
        }
        return file;
    }

    public static String convertFileExtensionToMIMEType(String fileName) {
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
