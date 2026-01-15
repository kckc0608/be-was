package security;

import webserver.auth.SessionManager;
import webserver.model.http.request.Request;
import webserver.model.http.request.RequestHeader;

import java.time.LocalDateTime;

import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;

public class AuthenticationManager {

    public static <T> boolean isAuthenticated(Request<T> request) {
        String sessionKey = request.cookies().get(COOKIE_SESSION_KEY);
        if (sessionKey == null) {
            return false;
        }

        return SessionManager.getSession(sessionKey)
                .map(sessionRecord -> !sessionRecord.expiredTime().isBefore(LocalDateTime.now()))
                .orElse(false);
    }

    // TODO : session 에 들어있는 유저 id 값이 존재하는 값인지 검증
    public static boolean isAuthenticated(RequestHeader requestHeader) {
        String sessionKey = requestHeader.cookies().get(COOKIE_SESSION_KEY);
        if (sessionKey == null) {
            return false;
        }

        return SessionManager.getSession(sessionKey)
                .map(sessionRecord -> !sessionRecord.expiredTime().isBefore(LocalDateTime.now()))
                .orElse(false);
    }
}
