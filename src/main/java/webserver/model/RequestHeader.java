package webserver.model;

import java.util.Map;

public record RequestHeader(
        String method,
        String url,
        String httpVersion,
        Map<String, String> headers
) {
    public static RequestHeader of(String method, String url, String httpVersion, Map<String, String> headers) {
        return new RequestHeader(method, url, httpVersion, headers);
    }
}
