package webserver.model.http;

import java.util.Map;

public record HttpHeader(
        String name,
        String value,
        Map<String, String> params
) {
    public static HttpHeader of(String name, String value, Map<String, String> params) {
        return new HttpHeader(name, value, params);
    }
}
