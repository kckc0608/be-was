package webserver.model.http;

import java.util.Map;
import java.util.Optional;

public record Request<T>(
        HttpMethod httpMethod,
        String uri,
        String httpVersion,
        Map<String, String> headers,
        Map<String, String> cookies,
        Optional<T> body
) {
    public static <T> Request<T> of(RequestHeader header, Optional<T> body) {
        return new Request<>(
                header.requestLine().httpMethod(),
                header.requestLine().uri(),
                header.requestLine().httpVersion(),
                header.headers(),
                header.cookies(),
                body);
    }
}
