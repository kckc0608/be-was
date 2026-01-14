package webserver.model.http.request;

import webserver.model.http.HttpMethod;

import java.util.Map;

public record Request<T>(
        HttpMethod httpMethod,
        String uri,
        String httpVersion,
        Map<String, String> headers,
        Map<String, String> cookies,
        T body
) {
    public static <T> Request<T> of(RequestHeader header, T body) {
        return new Request<>(
                header.requestLine().httpMethod(),
                header.requestLine().uri(),
                header.requestLine().httpVersion(),
                header.headers(),
                header.cookies(),
                body);
    }
}
