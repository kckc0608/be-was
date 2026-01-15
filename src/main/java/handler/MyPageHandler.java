package handler;

import exception.CustomException;
import model.User;
import security.AuthenticationManager;
import view.MyPageView;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.StaticResourceUtil;

import static exception.ErrorCode.PAGE_NOT_ACCESSABLE_NOT_AUTHENTICATED;

@Handler
public class MyPageHandler extends DynamicHandler<Void> {

    @Override
    public String getHandlingPath() {
        return "/mypage";
    }

    @Override
    protected Response get(Request<Void> request) {
        User currentUser = AuthenticationManager.getAuthentication(request).orElseThrow(
                () -> new CustomException(PAGE_NOT_ACCESSABLE_NOT_AUTHENTICATED));

        String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(".html");
        String page = MyPageView.render(currentUser);

        return Response.ok(request, mimeType, page.getBytes());
    }
}
