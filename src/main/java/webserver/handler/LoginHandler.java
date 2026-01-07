package webserver.handler;

import db.Database;
import model.User;
import webserver.model.Request;
import webserver.model.Response;
import webserver.util.HttpRequestParser;

import java.util.Map;

public class LoginHandler extends AbstractHandler {

    private static LoginHandler instance;

    private LoginHandler() {}

    public static LoginHandler getInstance() {
        if (instance == null) {
            instance = new LoginHandler();
        }
        return instance;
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
            throw new IllegalArgumentException("user not exists");
        }

        // TODO : 비밀번호 해시?
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("password not match");
        }

        return Response.redirect(request, "/index.html");
    }
}
