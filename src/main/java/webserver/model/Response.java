package webserver.model;

public record Response(
        StatusCode statusCode,
        ResponseHeader headers,
        byte[] body
) {}
