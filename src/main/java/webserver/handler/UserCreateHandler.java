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
        Map<String, String> params = parseRequestParams(requestHeader.url());
        // TODO : user 삭제가 없으므로 단순 시퀀스 증가로 user id 구현 - 추후 유저 삭제를 고려하여 별도 시퀀스 로직을 고민
        String userId = Database.findAll().size() + "";
        User user = new User(
                userId,
                params.get("password"),
                params.get("username"),
                params.get("email")
        );
        Database.addUser(user);

        Map<String, String> headers = new HashMap<>();
        headers.put("Location", "/user/" + userId);

        ResponseHeader responseHeader = new ResponseHeader(
                requestHeader.httpVersion(),
                StatusCode.CREATED,
                headers
        );
        return new Response(responseHeader, new byte[0]);
    }

    private Map<String, String> parseRequestParams(String url) {
        Map<String, String> params = new HashMap<>();
        String queryString = url.substring(url.indexOf('?'));
        String[] queryPairs = queryString.split("&");
        for (String pair : queryPairs) {
            String[] keyValue = pair.split("=");
            params.put(keyValue[0], keyValue[1]);
        }

        return params;
    }
}
