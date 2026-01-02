package webserver;

import webserver.handler.Handler;
import webserver.handler.StaticResourceHandler;
import webserver.handler.UserCreateHandler;

import java.util.HashMap;
import java.util.Map;

public class HandlerMapper {

    private static HandlerMapper instance;

    private Map<String, Handler> handlers = new HashMap<>();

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
        return handlers.getOrDefault(path, StaticResourceHandler.getInstance());
    }
}
