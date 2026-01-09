package webserver.core;

import webserver.core.handler.Handler;

import java.util.HashMap;
import java.util.Map;

public class HandlerMapper {

    private static HandlerMapper instance;

    private final Handler defaultHandler;
    private final Map<String, Handler> handlers = new HashMap<>();

    public static HandlerMapper getInstance() {
        if (instance == null) {
            instance = new HandlerMapper();
        }
        return instance;
    }

    private HandlerMapper() {
        defaultHandler = ApplicationContext.getDefaultHandler();
        ApplicationContext.getHandlers().forEach(
                handler -> handlers.put(handler.getHandlingPath(), handler));
    }

    public Handler getHandler(String path) {
        return handlers.getOrDefault(path, defaultHandler);
    }
}
