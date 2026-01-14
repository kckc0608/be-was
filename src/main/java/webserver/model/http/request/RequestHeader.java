package webserver.model.http.request;

import java.util.Map;

public record RequestHeader(
        RequestLine requestLine,
        Map<String, String> headers,
        Map<String, String> cookies) {

    public static RequestHeader of(RequestLine requestLine, Map<String, String> headers, Map<String, String> cookies) {
        return new RequestHeader(requestLine, headers, cookies);
    }
}
