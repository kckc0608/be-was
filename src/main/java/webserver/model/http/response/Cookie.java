package webserver.model.http.response;

import java.time.LocalDateTime;
import java.util.Map;

public record Cookie(
        String name,
        String value,
        LocalDateTime expires,
        Long maxAge,
        String domain,
        String path,
        Boolean isSecure,
        Boolean isHttpOnly
) {
    public static Cookie basicCookie(String name, String value, Long maxAge) {
        return new Cookie(name, value, null, maxAge, null, "/", false, false);
    }

    public static Cookie emptyCookie(String name) {
        return new Cookie(name, null, null, 0L, null, "/", false, false);
    }

    public static Cookie of(String cookieName, String cookieValue, Map<String, String> cookieFields) {
        return new Cookie(
                cookieName,
                cookieValue,
                null,
                Long.parseLong(cookieFields.get("Max-Age")),
                cookieFields.get("Domain"),
                cookieFields.get("Path"),
                cookieFields.containsKey("Secure"),
                cookieFields.containsKey("HttpOnly")
        );
    }
}
