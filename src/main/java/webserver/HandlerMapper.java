package webserver;

import webserver.handler.Handler;
import webserver.handler.StaticResourceHandler;
import webserver.handler.UserCreateHandler;

import java.util.HashMap;
import java.util.Map;

public class HandlerMapper {

    private final Map<String, Handler> handlers = new HashMap<>();
    private final Handler defaultHandler = StaticResourceHandler.getInstance();

    private static HandlerMapper instance;

    public static HandlerMapper getInstance() {
        if (instance == null) {
            instance = new HandlerMapper();
        }
        return instance;
    }

    private HandlerMapper() {
        handlers.put("/user/create", UserCreateHandler.getInstance());
    }

    public Handler getHandler(String path) {
        return handlers.getOrDefault(path, defaultHandler);
    }
}
