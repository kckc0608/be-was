package handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.auth.AuthenticationManager;
import webserver.core.handler.DynamicHandler;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.FileUtil;
import webserver.util.StaticResourceUtil;

import java.io.File;

public class HomePageHandler extends DynamicHandler {

    private static final Logger logger = LoggerFactory.getLogger(HomePageHandler.class);

    private static HomePageHandler instance;

    public static HomePageHandler getInstance() {
        if (instance == null) {
            instance = new HomePageHandler();
        }
        return instance;
    }

    @Override
    public String getHandlingPath() {
        return "/index.html";
    }

    @Override
    protected Response get(Request request) {
        logger.info("[HomePageHandler] Get HomePage with request {}", request);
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
        return AuthenticationManager.isAuthenticated(request);
    }
}
