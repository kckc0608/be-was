package webserver.handler;

import db.Database;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.DynamicHandler;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.HttpRequestParser;

import java.util.Map;

public class UserCreateHandler extends DynamicHandler {

    private static final Logger logger = LoggerFactory.getLogger(UserCreateHandler.class);

    private static UserCreateHandler instance;

    private UserCreateHandler() {}

    public static UserCreateHandler getInstance() {
        if (instance == null) {
            instance = new UserCreateHandler();
        }
        return instance;
    }

    @Override
    public String getHandlingPath() {
        return "/user/create";
    }

    @Override
    public Response post(Request request) {
        Map<String, String> formData = HttpRequestParser.parseFormData(request.body());
        User user = new User(
                formData.get("username"),
                formData.get("password"),
                formData.get("nickname"),
                formData.get("email")
        );
        Database.addUser(user);

        String redirectPath = "/index.html";

        return Response.redirect(request, redirectPath).build();
    }
}
