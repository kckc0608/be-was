package webserver.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.Handler;

import java.util.HashMap;
import java.util.Map;

public class HandlerMapper {

    private static final Logger logger = LoggerFactory.getLogger(HandlerMapper.class);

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
        logger.info("[HandlerMapper] Getting handler for {}", path);
        return handlers.getOrDefault(path, defaultHandler);
    }
}
