package webserver.core;

import config.SecurityConfig;
import db.UserDatabase;
import webserver.model.http.RequestHeader;
import webserver.model.http.Response;
import webserver.util.UrlParser;

import java.util.Map;
import java.util.Optional;

import static webserver.auth.AuthenticationManager.isAuthenticated;

// TODO : 만약 추가적인 Gate 클래스가 필요해지면 인터페이스로 분리
public class AuthenticationGate {

    private final UserDatabase userDatabase;
    private final Map<String, Boolean> shouldAuthenticated;

    public AuthenticationGate(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
        // TODO : SecurityConfig 에 직접 의존하는 결합 끊어내기
        this.shouldAuthenticated = SecurityConfig.getShouldAuthenticated();
    }

    public Optional<Response> block(RequestHeader requestHeader) {
        String path = UrlParser.getPath(requestHeader.requestLine().uri());
        if (shouldAuthenticated.getOrDefault(path, false) && !isAuthenticated(requestHeader)) {
            return Optional.of(Response.redirect(requestHeader, "/login").build());
        }
        return Optional.empty();
    }
}
