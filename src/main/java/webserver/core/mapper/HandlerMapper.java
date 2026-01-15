package webserver.core.mapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.IHandler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HandlerMapper {

    private static final Logger logger = LoggerFactory.getLogger(HandlerMapper.class);

    private final IHandler<?> defaultHandler;
    private final Map<String, IHandler<?>> handlers = new HashMap<>();

    public HandlerMapper(IHandler<?> defaultHandler) {
        this.defaultHandler = defaultHandler;
    }

    public IHandler<?> getHandler(String path) {
        logger.info("[HandlerMapper] Getting handler for {}", path);
        return handlers.getOrDefault(path, defaultHandler);
    }

    public void initMappingTable(List<DynamicHandler<?>> handlers) {
        handlers.forEach(handler -> this.handlers.put(handler.getHandlingPath(), handler));
    }
}
