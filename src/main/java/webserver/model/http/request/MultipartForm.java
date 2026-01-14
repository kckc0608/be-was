package webserver.model.http.request;

import webserver.model.http.HttpHeader;

import java.util.List;
import java.util.Map;

public record MultipartForm(
        Map<String, Part> parts
) {
    public record Part(
            Map<String, HttpHeader> headers,
            String name,
            String fileName,
            byte[] data
    ) {
        public static Part of(Map<String, HttpHeader> headers, String name, String fileName, byte[] data) {
            return new Part(headers, name, fileName, data);
        }
    }
}
