package webserver.handler;

import db.Database;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.model.RequestHeader;
import webserver.model.Response;
import webserver.util.UrlParser;

import java.util.Map;

public class UserCreateHandler extends AbstractHandler {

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
    public Response post(RequestHeader requestHeader) {
        Map<String, String> params = UrlParser.getParams(requestHeader.requestLine().uri());
        User user = new User(
                params.get("username"),
                params.get("password"),
                params.get("nickname"),
                params.get("email")
        );
        Database.addUser(user);

        String urlPath = "/user/" + user.getName();

        return Response.created(requestHeader, urlPath);
    }
}
