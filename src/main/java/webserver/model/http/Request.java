package webserver.model.http;

import java.util.Map;

public record Request<T>(
        HttpMethod httpMethod,
        String uri,
        String httpVersion,
        Map<String, String> headers,
        Map<String, String> cookies,
        T body
) {
    public static <T> Request<T> of(RequestLine requestLine, Map<String, String> headers, Map<String, String> cookies, T body) {
        return new Request<>(requestLine.httpMethod(), requestLine.uri(), requestLine.httpVersion(), headers, cookies, body);
    }
}
