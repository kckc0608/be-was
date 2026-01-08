package webserver.model;

import java.time.LocalDateTime;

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
}
