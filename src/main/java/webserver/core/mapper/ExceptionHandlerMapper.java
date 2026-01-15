package webserver.core.mapper;

import exception.CustomException;
import exception.ExceptionHandler;
import webserver.model.http.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class ExceptionHandlerMapper {

    private static final Map<Class<? extends Throwable>, Function<Throwable, Response>> handlers = new HashMap<>();

    // TODO : 구현에 의존하지 않도록 바꿀 수 있는 방법 고민
    public ExceptionHandlerMapper(ExceptionHandler exceptionHandler) {
        handlers.put(Exception.class, (e) -> exceptionHandler.handleException((Exception) e));
        handlers.put(CustomException.class, (e) -> exceptionHandler.handleCustomException((CustomException) e));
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
