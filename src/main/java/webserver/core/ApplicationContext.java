package webserver.core;

import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import exception.ExceptionHandler;
import webserver.core.handler.StaticResourceHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApplicationContext {

    private static Map<Class<?>, Object> container = new HashMap<>();

    public static void addObject(Object object) {
        container.put(object.getClass(), object);
    }

    public static <T> T getObject(Class<T> clazz) {
        T object = clazz.cast(container.get(clazz));
        if (object == null) {
            throw new RuntimeException("[ApplicationContext] failed to get " + clazz.getName() + " object.");
        }
        return object;
    }

    public static List<DynamicHandler> getHandlers() {
        List<DynamicHandler> handlers = new ArrayList<>();
        for (Object object : container.values()) {
            if (object instanceof DynamicHandler) {
                handlers.add((DynamicHandler) object);
            }
        }
        return handlers;
    }

    public static Handler getDefaultHandler() {
        // TODO : StaticResourceHandler 라는 외부의 객체에 직접 의존하지 않도록 분리 필요
        return getObject(StaticResourceHandler.class);
    }

    public static HandlerMapper getHandlerMapper() {
        return getObject(HandlerMapper.class);
    }

    public static ExceptionHandlerMapper getExceptionHandlerMapper() {
        return getObject(ExceptionHandlerMapper.class);
    }

    public static ExceptionHandler getExceptionHandler() {
        return getObject(ExceptionHandler.class);
    }
}
