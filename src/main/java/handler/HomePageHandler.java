package handler;

import webserver.core.handler.DynamicHandler;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.FileUtil;
import webserver.util.StaticResourceUtil;

import java.io.File;

public class HomePageHandler extends DynamicHandler {

    private static HomePageHandler instance;

    public static HomePageHandler getInstance() {
        if (instance == null) {
            instance = new HomePageHandler();
        }
        return instance;
    }

    @Override
    public String getHandlingPath() {
        return "/";
    }

    @Override
    protected Response get(Request request) {
        File homePageFile = getPageFile(request);
        String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(homePageFile.getName());
        byte[] fileContent = FileUtil.getFileContent(homePageFile);
        return Response.ok(request, mimeType, fileContent);
    }

    private File getPageFile(Request request) {
        if (isLoggedIn(request)) {
            return StaticResourceUtil.getStaticResource("/main");
        }
        return StaticResourceUtil.getStaticResource("/");
    }

    private boolean isLoggedIn(Request request) {
        return false;
    }
}
