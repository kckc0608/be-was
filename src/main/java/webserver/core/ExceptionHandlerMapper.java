package webserver.core;

import webserver.exception.CustomException;
import webserver.handler.ExceptionHandler;
import webserver.model.http.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class ExceptionHandlerMapper {

    private static ExceptionHandlerMapper instance;

    private static final Map<Class<? extends Throwable>, Function<Throwable, Response>> handlers = new HashMap<>();

    private final ExceptionHandler exceptionHandler = ExceptionHandler.getInstance();

    public static ExceptionHandlerMapper getInstance() {
        if (instance == null) {
            instance = new ExceptionHandlerMapper();
        }
        return instance;
    }

    private ExceptionHandlerMapper() {
        handlers.put(CustomException.class, (e) -> exceptionHandler.handleCustomException((CustomException) e));
        handlers.put(Exception.class, (e) -> exceptionHandler.handleException((Exception) e));
    }

    public Response handleException(Throwable ex) {
        Function<Throwable, Response> handler;
        Class<?> exceptionClass = ex.getClass();
        while ((handler = handlers.get(exceptionClass)) == null) {
            exceptionClass = exceptionClass.getSuperclass();
        }
        return handler.apply(ex);
    }
}
