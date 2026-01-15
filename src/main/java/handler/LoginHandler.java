package handler;

import db.UserDatabase;
import model.User;
import webserver.auth.SessionManager;
import webserver.core.handler.DynamicHandler;
import exception.CustomException;
import webserver.core.handler.Handler;
import webserver.model.http.response.Cookie;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.HttpRequestParser;

import java.util.Map;

import static exception.ErrorCode.LOGIN_FAILED_EMPTY_PASSWORD;
import static exception.ErrorCode.LOGIN_FAILED_EMPTY_USERNAME;
import static exception.ErrorCode.AUTHENTICATION_FAILED_USER_NOT_EXISTS;
import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;
import static webserver.constant.WebServerConstant.SESSION_TIMEOUT;
import static exception.ErrorCode.AUTHENTICATION_FAILED_WRONG_PASSWORD;

@Handler
public class LoginHandler extends DynamicHandler<String> {

    private final UserDatabase userDatabase;

    public LoginHandler(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
    }

    @Override
    public String getHandlingPath() {
        return "/user/login";
    }

    @Override
    protected Response post(Request<String> request) {
        Map<String, String> formData = HttpRequestParser.parseFormData(request.body());

        validateLoginRequestForm(formData);

        String username = formData.get("username");
        String password = formData.get("password");

        User user = userDatabase.findUserById(username)
                .orElseThrow(() -> new CustomException(AUTHENTICATION_FAILED_USER_NOT_EXISTS));

        // TODO : 비밀번호 해시?
        if (!user.getPassword().equals(password)) {
            throw new CustomException(AUTHENTICATION_FAILED_WRONG_PASSWORD);
        }

        String sessionKey = SessionManager.createSession(user);

        return Response.redirect(request, "/index.html")
                .cookie(Cookie.basicCookie(COOKIE_SESSION_KEY, sessionKey, SESSION_TIMEOUT))
                .build();
    }

    private void validateLoginRequestForm(Map<String, String> loginRequestForm) {
        String username = loginRequestForm.get("username");
        String password = loginRequestForm.get("password");
        if (username == null || username.isBlank()) {
            throw new CustomException(LOGIN_FAILED_EMPTY_USERNAME);
        }
        if (password == null || password.isBlank()) {
            throw new CustomException(LOGIN_FAILED_EMPTY_PASSWORD);
        }
    }
}
