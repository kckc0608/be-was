package webserver.handler;

import db.Database;
import model.User;
import webserver.auth.SessionManager;
import webserver.core.handler.DynamicHandler;
import webserver.exception.CustomException;
import webserver.model.http.Cookie;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.HttpRequestParser;

import java.util.Map;

import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;
import static webserver.constant.WebServerConstant.SESSION_TIMEOUT;
import static webserver.exception.ErrorCode.LOGIN_FAILED_WRONG_PASSWORD;
import static webserver.exception.ErrorCode.USER_NOT_EXISTS;

public class LoginHandler extends DynamicHandler {

    private static LoginHandler instance;

    private LoginHandler() {}

    public static LoginHandler getInstance() {
        if (instance == null) {
            instance = new LoginHandler();
        }
        return instance;
    }

    @Override
    public String getHandlingPath() {
        return "/user/login";
    }

    @Override
    protected Response post(Request request) {
        Map<String, String> formData = HttpRequestParser.parseFormData(request.body());
        String username = formData.get("username");
        String password = formData.get("password");
        if (username == null) {
            throw new IllegalArgumentException("username is required");
        }

        User user = Database.findUserById(username);
        if (user == null) {
            throw new CustomException(USER_NOT_EXISTS);
        }

        // TODO : 비밀번호 해시?
        if (!user.getPassword().equals(password)) {
            throw new CustomException(LOGIN_FAILED_WRONG_PASSWORD);
        }

        String sessionKey = SessionManager.createSession(user);

        return Response.redirect(request, "/index.html")
                .cookie(Cookie.basicCookie(COOKIE_SESSION_KEY, sessionKey, SESSION_TIMEOUT))
                .build();
    }
}
