package webserver.model;

import java.util.HashMap;

public class Response {

    private ResponseHeader header;
    private byte[] body;

    public static Response methodNotAllowed(RequestHeader requestHeader) {
        return Response.builder()
                .httpVersion(requestHeader.requestLine().httpVersion())
                .statusCode(StatusCode.METHOD_NOT_ALLOWED)
                .build();
    }

    public Response(ResponseHeader header, byte[] body) {
        this.header = header;
        this.body = body;
    }

    private Response() {}

    private static ResponseBuilder builder() {
        return new ResponseBuilder();
    }

    private static class ResponseBuilder {

        private final Response response;

        public ResponseBuilder() {
            response = new Response();
        }

        public ResponseBuilder httpVersion(String httpVersion) {
            ResponseHeader originResponseHeader = response.header;
            response.header = new ResponseHeader(
                    httpVersion,
                    originResponseHeader != null ? originResponseHeader.statusCode() : StatusCode.OK,
                    originResponseHeader != null ? originResponseHeader.headers() : new HashMap<>()
            );
            return this;
        }

        public ResponseBuilder statusCode(StatusCode statusCode) {
            ResponseHeader originResponseHeader = response.header;
            response.header = new ResponseHeader(
                    originResponseHeader != null ? originResponseHeader.httpVersion() : "HTTP/1.1",
                    statusCode,
                    originResponseHeader != null ? originResponseHeader.headers() : new HashMap<>()
            );
            return this;
        }

        public ResponseBuilder header(ResponseHeader header) {
            response.header = header;
            return this;
        }

        public ResponseBuilder body(byte[] body) {
            response.body = body;
            return this;
        }

        public Response build() {
            return response;
        }
    }
}
