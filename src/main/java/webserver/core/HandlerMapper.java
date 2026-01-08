package webserver.core;

import webserver.core.handler.Handler;
import webserver.handler.LoginHandler;
import webserver.handler.LogoutHandler;
import webserver.handler.StaticResourceHandler;
import webserver.handler.UserCreateHandler;

import java.util.HashMap;
import java.util.Map;

public class HandlerMapper {

    private static HandlerMapper instance;

    private final Map<String, Handler> handlers = new HashMap<>();
    private final Handler defaultHandler = StaticResourceHandler.getInstance();

    public static HandlerMapper getInstance() {
        if (instance == null) {
            instance = new HandlerMapper();
        }
        return instance;
    }

    private HandlerMapper() {
        handlers.put("/user/create", UserCreateHandler.getInstance());
        handlers.put("/user/login", LoginHandler.getInstance());
        handlers.put("/user/logout", LogoutHandler.getInstance());
    }

    public Handler getHandler(String path) {
        return handlers.getOrDefault(path, defaultHandler);
    }
}
