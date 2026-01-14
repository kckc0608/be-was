package webserver.config;

import exception.ExceptionHandler;
import webserver.core.AuthenticationGate;
import webserver.core.ExceptionHandlerMapper;
import webserver.core.HandlerMapper;
import webserver.core.handler.StaticResourceHandler;

public class WebServerConfig {

    private WebServerConfig() {}

    public static StaticResourceHandler getStaticResourceHandler() {
        return new StaticResourceHandler();
    }

    // TODO : StaticResourceHandler 클래스에 직접 의존하지 않도록 분리할 수 있을까?
    public static HandlerMapper getHandlerMapper(StaticResourceHandler staticResourceHandler) {
        return new HandlerMapper(staticResourceHandler);
    }

    public static ExceptionHandler getExceptionHandler() {
        return new ExceptionHandler();
    }

    public static ExceptionHandlerMapper getExceptionHandlerMapper(ExceptionHandler exceptionHandler) {
        return new ExceptionHandlerMapper(exceptionHandler);
    }

    public static AuthenticationGate getAuthenticationGate() {
        return new AuthenticationGate();
    }
}
