package webserver.handler;

import webserver.auth.SessionManager;
import webserver.core.handler.DynamicHandler;
import webserver.exception.CustomException;
import webserver.model.http.Cookie;
import webserver.model.http.Request;
import webserver.model.http.Response;

import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;
import static webserver.exception.ErrorCode.LOGOUT_FAILED_SESSION_KEY_NOT_FOUND;

public class LogoutHandler extends DynamicHandler {

    private static LogoutHandler instance;

    public static LogoutHandler getInstance() {
        if (instance == null) {
            instance = new LogoutHandler();
        }
        return instance;
    }

    private LogoutHandler() {}

    @Override
    public String getHandlingPath() {
        return "/user/logout";
    }

    @Override
    protected Response post(Request request) {
        String sessionKey = request.cookies().get(COOKIE_SESSION_KEY);
        if (sessionKey == null) {
            throw new CustomException(LOGOUT_FAILED_SESSION_KEY_NOT_FOUND);
        }
        SessionManager.deleteSession(sessionKey);
        return Response.ok(request)
                .cookie(Cookie.emptyCookie(COOKIE_SESSION_KEY))
                .build();
    }
}
