package handler;

import db.UserDatabase;
import model.User;
import webserver.auth.SessionManager;
import webserver.core.handler.DynamicHandler;
import exception.CustomException;
import webserver.core.handler.Handler;
import webserver.model.http.Cookie;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.HttpRequestParser;

import java.util.Map;

import static exception.ErrorCode.LOGIN_FAILED_EMPTY_PASSWORD;
import static exception.ErrorCode.LOGIN_FAILED_EMPTY_USERNAME;
import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;
import static webserver.constant.WebServerConstant.SESSION_TIMEOUT;
import static exception.ErrorCode.LOGIN_FAILED_WRONG_PASSWORD;
import static exception.ErrorCode.USER_NOT_EXISTS;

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
        System.out.println(request.body().get().getClass().getName());
        String data = request.body().orElseThrow();
        Map<String, String> formData = HttpRequestParser.parseFormData(data);

        validateLoginRequestForm(formData);

        String username = formData.get("username");
        String password = formData.get("password");

        User user = userDatabase.findUserById(username);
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
