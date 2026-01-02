package webserver.model;

import java.util.Map;

public record ResponseHeader(
        String httpVersion,
        StatusCode statusCode,
        Map<String, String> headers
) {}
