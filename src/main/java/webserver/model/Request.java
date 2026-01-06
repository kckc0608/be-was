package webserver.model;

import java.util.Map;

public record Request(
        HttpMethod httpMethod,
        String uri,
        String httpVersion,
        Map<String, String> headers,
        String body
) {
    public static Request of(RequestLine requestLine, Map<String, String> headers, String body) {
        return new Request(requestLine.httpMethod(), requestLine.uri(), requestLine.httpVersion(), headers, body);
    }
}
