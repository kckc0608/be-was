package config;

import db.CommentDatabase;
import db.impl.CommentH2Database;
import db.impl.PostH2Database;
import db.PostDatabase;
import db.UserDatabase;
import db.impl.UserMemoryDatabase;
import exception.ExceptionHandler;
import webserver.core.AuthenticationGate;
import webserver.core.ExceptionHandlerMapper;
import webserver.core.HandlerMapper;
import webserver.core.handler.StaticResourceHandler;

public class AppConfig {

    // TODO : 웹서버의 코어 객체를 등록하는 메서드는 웹서버 내부로 분리하도록 수정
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

    public static AuthenticationGate getAuthenticationGate(UserDatabase userDatabase) {
        return new AuthenticationGate(userDatabase);
    }

    public static PostDatabase getPostDatabase() {
        return new PostH2Database();
    }

    public static UserDatabase getUserDatabase() {
        return new UserMemoryDatabase();
    }

    public static CommentDatabase getCommentDatabase() {
        return new CommentH2Database();
    }
}
