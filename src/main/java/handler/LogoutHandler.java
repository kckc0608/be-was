package handler;

import webserver.auth.SessionManager;
import webserver.core.handler.DynamicHandler;
import exception.CustomException;
import webserver.core.handler.Handler;
import webserver.model.http.Cookie;
import webserver.model.http.Request;
import webserver.model.http.Response;

import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;
import static exception.ErrorCode.LOGOUT_FAILED_SESSION_KEY_NOT_FOUND;

@Handler
public class LogoutHandler extends DynamicHandler<String> {

    @Override
    public String getHandlingPath() {
        return "/user/logout";
    }

    @Override
    protected Response post(Request<String> request) {
        String sessionKey = request.cookies().get(COOKIE_SESSION_KEY);
        if (sessionKey == null) {
            throw new CustomException(LOGOUT_FAILED_SESSION_KEY_NOT_FOUND);
        }
        SessionManager.deleteSession(sessionKey);
        return Response.redirect(request, "/index.html")
                .cookie(Cookie.emptyCookie(COOKIE_SESSION_KEY))
                .build();
    }
}
