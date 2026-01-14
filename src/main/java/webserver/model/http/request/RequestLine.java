package webserver.model.http.request;

import webserver.model.http.HttpMethod;

public record RequestLine(
        HttpMethod httpMethod,
        String uri,
        String httpVersion
) {

    public static RequestLine of(HttpMethod method, String url, String httpVersion) {
        return new RequestLine(method, url, httpVersion);
    }
}
