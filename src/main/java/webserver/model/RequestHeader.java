package webserver.model;

import java.util.Map;

public record RequestHeader(
        RequestLine requestLine,
        Map<String, String> headers
) {
    public static RequestHeader of(RequestLine requestLine, Map<String, String> headers) {
        return new RequestHeader(requestLine, headers);
    }
}
