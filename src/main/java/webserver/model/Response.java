package webserver.model;

public record Response(
        ResponseHeader header,
        byte[] body
) {}
