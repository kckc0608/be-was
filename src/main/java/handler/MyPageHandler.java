package handler;

import webserver.auth.AuthenticationManager;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.FileUtil;
import webserver.util.StaticResourceUtil;

import java.io.File;

@Handler
public class MyPageHandler extends DynamicHandler<Void> {

    @Override
    public String getHandlingPath() {
        return "/mypage";
    }

    @Override
    protected Response get(Request<Void> request) {
        if (AuthenticationManager.isAuthenticated(request)) {
            File mypageFile = StaticResourceUtil.getStaticResourceFile(request.uri());
            String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(mypageFile.getName());
            byte[] fileContent = FileUtil.getFileContent(mypageFile);
            return Response.ok(request, mimeType, fileContent);
        }
        return Response.redirect(request, "/login").build();
    }
}
