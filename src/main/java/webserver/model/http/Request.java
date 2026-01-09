package webserver.model.http;

import java.util.Map;

public record Request(
        HttpMethod httpMethod,
        String uri,
        String httpVersion,
        Map<String, String> headers,
        Map<String, String> cookies,
        String body
) {
    public static Request of(RequestLine requestLine, Map<String, String> headers, Map<String, String> cookies, String body) {
        return new Request(requestLine.httpMethod(), requestLine.uri(), requestLine.httpVersion(), headers, cookies, body);
    }
}
