package webserver.handler;

import db.Database;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.RequestHandler;
import webserver.model.RequestHeader;
import webserver.model.Response;
import webserver.model.ResponseHeader;
import webserver.model.StatusCode;
import webserver.util.UrlParser;

import java.util.HashMap;
import java.util.Map;

public class UserCreateHandler implements Handler {

    private static final Logger logger = LoggerFactory.getLogger(RequestHandler.class);

    private static UserCreateHandler instance;

    private UserCreateHandler() {}

    public static UserCreateHandler getInstance() {
        if (instance == null) {
            instance = new UserCreateHandler();
        }
        return instance;
    }

    @Override
    public Response handle(RequestHeader requestHeader) {
        Map<String, String> params = UrlParser.getParams(requestHeader.requestLine().uri());
        User user = new User(
                params.get("username"),
                params.get("password"),
                params.get("nickname"),
                params.get("email")
        );
        Database.addUser(user);

        Map<String, String> headers = new HashMap<>();
        headers.put("Location", "/user/" + user.getName());

        ResponseHeader responseHeader = new ResponseHeader(
                requestHeader.requestLine().httpVersion(),
                StatusCode.CREATED,
                headers
        );
        return new Response(responseHeader, new byte[0]);
    }
}
