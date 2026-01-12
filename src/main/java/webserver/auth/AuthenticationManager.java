package webserver.auth;

import webserver.model.http.Request;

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
}
