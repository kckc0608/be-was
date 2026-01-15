package security;

import config.SecurityConfig;
import db.UserDatabase;
import exception.CustomException;
import model.User;
import webserver.model.http.request.RequestHeader;
import webserver.model.http.response.Response;
import webserver.util.UrlParser;

import java.util.Map;
import java.util.Optional;

import static exception.ErrorCode.AUTHENTICATION_FAILED_USER_NOT_EXISTS;
import static security.AuthenticationManager.isAuthenticated;

// TODO : 만약 추가적인 Gate 클래스가 필요해지면 인터페이스로 분리
public class AuthenticationGate {

    // TODO : 엄밀하게 로그인 체크를 하려면 유저 디비를 뒤져야 하는데,
    //  웹서버 스펙인 AuthenticateGate가 어플리케이션 스택인 UserDatabase 에 의존하는 문제 발생
    //  스프링처럼 Filter 와 같이 핸들러 매퍼 전에 호출하는 로직을 처리하는 클래스를 추상화하고
    //  어플리케이션 레벨에서 이를 구체적으로 구현하는게 좋겠다는 고민이 듦.
    private final UserDatabase userDatabase;
    private final Map<String, Boolean> shouldAuthenticated;

    public AuthenticationGate(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
        // TODO : SecurityConfig 에 직접 의존하는 결합 끊어내기
        this.shouldAuthenticated = SecurityConfig.getShouldAuthenticated();
    }

    public Optional<Response> block(RequestHeader requestHeader) {
        String path = UrlParser.getPath(requestHeader.requestLine().uri());
        if (shouldAuthenticated.getOrDefault(path, false)) {
            return Optional.of(Response.redirect(requestHeader, "/login").build());
        }

        return AuthenticationManager.getAuthenticatedUsername(requestHeader)
                .flatMap(username -> {
                    User user = userDatabase.findUserById(username)
                            .orElseThrow(() -> new CustomException(AUTHENTICATION_FAILED_USER_NOT_EXISTS));
                    AuthenticationManager.setAuthentication(user);
                    return Optional.<Response>empty();
                })
                .or(() -> Optional.of(Response.redirect(requestHeader, "/login").build()));
    }
}
