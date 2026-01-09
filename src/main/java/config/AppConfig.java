package config;

import exception.ExceptionHandler;
import handler.HomePageHandler;
import handler.LoginHandler;
import handler.LogoutHandler;
import handler.MyPageHandler;
import handler.UserCreateHandler;
import webserver.core.ExceptionHandlerMapper;
import webserver.core.HandlerMapper;
import webserver.core.handler.StaticResourceHandler;

public class AppConfig {

    public static UserCreateHandler getUserCreateHandler() {
        return new UserCreateHandler();
    }

    public static LoginHandler getLoginHandler() {
        return new LoginHandler();
    }

    public static LogoutHandler getLogoutHandler() {
        return new LogoutHandler();
    }

    public static HomePageHandler getHomePageHandler() {
        return new HomePageHandler();
    }

    public static MyPageHandler getMyPageHandler() {
        return new MyPageHandler();
    }

    public static StaticResourceHandler getStaticResourceHandler() {
        return new StaticResourceHandler();
    }

    // TODO : StaticResourceHandler 라는 외부의 객체에 직접 의존하지 않도록 분리 필요
    public static HandlerMapper getHandlerMapper(StaticResourceHandler staticResourceHandler) {
        return new HandlerMapper(staticResourceHandler);
    }

    public static ExceptionHandler getExceptionHandler() {
        return new ExceptionHandler();
    }

    public static ExceptionHandlerMapper getExceptionHandlerMapper(ExceptionHandler exceptionHandler) {
        return new ExceptionHandlerMapper(exceptionHandler);
    }
}
