package handler;

import db.UserDatabase;
import exception.CustomException;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.HttpRequestParser;

import java.util.Map;

import static exception.ErrorCode.USER_REGISTRATION_FAILED_EMPTY_EMAIL;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_EMPTY_NICKNAME;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_EMPTY_PASSWORD;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_EMPTY_USERNAME;

@Handler
public class UserCreateHandler extends DynamicHandler<String> {

    private static final Logger logger = LoggerFactory.getLogger(UserCreateHandler.class);

    private final UserDatabase userDatabase;

    public UserCreateHandler(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
    }

    @Override
    public String getHandlingPath() {
        return "/user/create";
    }

    @Override
    public Response post(Request<String> request) {
        Map<String, String> formData = HttpRequestParser.parseFormData(request.body());

        validateUserCreateFormData(formData);

        User user = new User(
                formData.get("username"),
                formData.get("password"),
                formData.get("nickname"),
                formData.get("email")
        );
        userDatabase.addUser(user);

        String redirectPath = "/index.html";

        return Response.redirect(request, redirectPath).build();
    }

    private void validateUserCreateFormData(Map<String, String> userCreateFormData) {
        String username = userCreateFormData.get("username");
        String password = userCreateFormData.get("password");
        String nickname = userCreateFormData.get("nickname");
        String email = userCreateFormData.get("email");
        if (username == null || username.isBlank()) {
            throw new CustomException(USER_REGISTRATION_FAILED_EMPTY_USERNAME);
        }
        if (password == null || password.isBlank()) {
            throw new CustomException(USER_REGISTRATION_FAILED_EMPTY_PASSWORD);
        }
        if (nickname == null || nickname.isBlank()) {
            throw new CustomException(USER_REGISTRATION_FAILED_EMPTY_NICKNAME);
        }
        if (email == null || email.isBlank()) {
            throw new CustomException(USER_REGISTRATION_FAILED_EMPTY_EMAIL);
        }
    }
}
