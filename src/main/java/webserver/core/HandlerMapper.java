package webserver.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HandlerMapper {

    private static final Logger logger = LoggerFactory.getLogger(HandlerMapper.class);

    private final Handler defaultHandler;
    private final Map<String, Handler> handlers = new HashMap<>();

    public HandlerMapper(Handler defaultHandler) {
        this.defaultHandler = defaultHandler;
    }

    public Handler getHandler(String path) {
        logger.info("[HandlerMapper] Getting handler for {}", path);
        return handlers.getOrDefault(path, defaultHandler);
    }

    public void initMappingTable(List<DynamicHandler> handlers) {
        handlers.forEach(handler -> this.handlers.put(handler.getHandlingPath(), handler));
    }
}
