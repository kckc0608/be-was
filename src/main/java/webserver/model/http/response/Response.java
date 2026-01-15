package webserver.model.http.response;

import webserver.model.http.StatusCode;
import webserver.model.http.request.Request;
import webserver.model.http.request.RequestHeader;

import java.util.HashMap;
import java.util.Map;

import static webserver.constant.WebServerConstant.DEFAULT_HTTP_VERSION;

public class Response {

    private String httpVersion;
    private StatusCode statusCode;
    private Map<String, String> headers = new HashMap<>();
    private Map<String, Cookie> cookies = new HashMap<>();
    private byte[] body = new byte[0];

    public static Response of(StatusCode statusCode, byte[] body) {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Length", body.length + "");
        return new Response(DEFAULT_HTTP_VERSION, statusCode, headers, body);
    }

    public static Response ok(Request<?> request, String contentType, byte[] body) {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Length", body.length + "");
        headers.put("Content-Type", contentType);
        return Response.builder()
                .httpVersion(request.httpVersion())
                .statusCode(StatusCode.OK)
                .headers(headers)
                .body(body)
                .build();
    }

    public static ResponseBuilder ok(Request<?> request) {
        return Response.builder()
                .httpVersion(request.httpVersion())
                .statusCode(StatusCode.OK);
    }

    public static Response created(Request<?> request, String createdPath) {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Location", createdPath);
        headers.put("Content-Length", "0");
        return Response.builder()
                .httpVersion(request.httpVersion())
                .statusCode(StatusCode.CREATED)
                .headers(headers)
                .build();
    }

    public static HttpHeaderBuilder redirect(Request<?> request, String redirectPath) {
        return Response.builder()
                .httpVersion(request.httpVersion())
                .statusCode(StatusCode.FOUND)
                .headers()
                    .addHeader("Location", redirectPath)
                    .addHeader("Content-Length", "0");
    }

    public static HttpHeaderBuilder redirect(RequestHeader requestHeader, String redirectPath) {
        return Response.builder()
                .httpVersion(requestHeader != null ? requestHeader.requestLine().httpVersion() : DEFAULT_HTTP_VERSION)
                .statusCode(StatusCode.FOUND)
                .headers()
                .addHeader("Location", redirectPath)
                .addHeader("Content-Length", "0");
    }

    public static Response methodNotAllowed(Request<?> request) {
        return Response.builder()
                .httpVersion(request.httpVersion())
                .statusCode(StatusCode.METHOD_NOT_ALLOWED)
                .build();
    }

    public static Response internalServerError(String message) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Length", message.getBytes().length + "");
        return Response.builder()
                .httpVersion(DEFAULT_HTTP_VERSION)
                .statusCode(StatusCode.INTERNAL_SERVER_ERROR)
                .headers(headers)
                .body(message.getBytes())
                .build();
    }

    private Response(String httpVersion, StatusCode statusCode, Map<String, String> headers, byte[] body) {
        this.httpVersion = httpVersion;
        this.statusCode = statusCode;
        this.headers = headers;
        this.body = body;
    }

    private Response() {}

    private static ResponseBuilder builder() {
        return new ResponseBuilder();
    }

    public String getHttpVersion() {
        return httpVersion;
    }

    public StatusCode getStatusCode() {
        return statusCode;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public Map<String, Cookie> getCookies() {
        return cookies;
    }

    public byte[] getBody() {
        return body;
    }

    public static class ResponseBuilder {

        private final Response response;

        private ResponseBuilder() {
            response = new Response();
        }

        private ResponseBuilder(Response response) {
            this.response = response;
        }

        public ResponseBuilder httpVersion(String httpVersion) {
            response.httpVersion = httpVersion;
            return this;
        }

        public ResponseBuilder statusCode(StatusCode statusCode) {
            response.statusCode = statusCode;
            return this;
        }

        public HttpHeaderBuilder headers(Map<String, String> headers) {
            response.headers = headers;
            return new HttpHeaderBuilder(response);
        }

        public HttpHeaderBuilder headers() {
            return new HttpHeaderBuilder(response);
        }

        public ResponseBuilder cookie(Cookie cookie) {
            response.cookies.put(cookie.name(), cookie);
            return new ResponseBuilder(response);
        }

        public ResponseBuilder body(byte[] body) {
            response.body = body;
            return this;
        }

        public Response build() {
            return response;
        }
    }

    public static class HttpHeaderBuilder {

        private final Response response;

        public HttpHeaderBuilder(Response response) {
            this.response = response;
        }

        public HttpHeaderBuilder addHeader(String key, String value) {
            response.headers.put(key, value);
            return this;
        }

        public ResponseBuilder cookie(Cookie cookie) {
            response.cookies.put(cookie.name(), cookie);
            return new ResponseBuilder(response);
        }

        public ResponseBuilder body(byte[] body) {
            response.body = body;
            return new ResponseBuilder(response);
        }

        public Response build() {
            return response;
        }
    }
}
