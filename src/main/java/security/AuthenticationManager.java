package security;

import model.User;
import webserver.auth.SessionManager;
import webserver.model.auth.SessionRecord;
import webserver.model.http.request.Request;
import webserver.model.http.request.RequestHeader;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;

public class AuthenticationManager {

    private static Map<String, User> authenticatedUsers = new HashMap<>();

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

    public static Optional<String> getAuthenticatedUsername(RequestHeader requestHeader) {
        String sessionKey = requestHeader.cookies().get(COOKIE_SESSION_KEY);
        if (sessionKey == null) {
            return Optional.empty();
        }

        return SessionManager.getSession(sessionKey)
                .filter(sessionRecord -> !sessionRecord.expiredTime().isBefore(LocalDateTime.now()))
                .map(SessionRecord::userId);
    }

    // TODO : Request 객체 안에 request header 넣어주기...
    public static Optional<String> getAuthenticatedUsername(Request<?> request) {
        String sessionKey = request.cookies().get(COOKIE_SESSION_KEY);
        if (sessionKey == null) {
            return Optional.empty();
        }

        return SessionManager.getSession(sessionKey)
                .filter(sessionRecord -> !sessionRecord.expiredTime().isBefore(LocalDateTime.now()))
                .map(SessionRecord::userId);
    }

    public static void setAuthentication(User user) {
        authenticatedUsers.put(user.getUserId(), user);
    }

    public static Optional<User> getAuthentication(Request<?> request) {
        return getAuthenticatedUsername(request).map(username -> authenticatedUsers.get(username));
    }
}
