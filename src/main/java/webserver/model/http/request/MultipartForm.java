package webserver.model.http.request;

import webserver.model.http.HttpHeader;

import java.util.Map;
import java.util.UUID;

public record MultipartForm(
        Map<String, Part> parts
) {
    public record Part(
            Map<String, HttpHeader> headers,
            String name,
            String fileName,
            byte[] data
    ) {
        public static Part of(Map<String, HttpHeader> headers, byte[] data) {
            // TODO : 대소문자 구분이 필요 없도록 헤더 enum 으로 빼기
            HttpHeader contentDispositionHeader = headers.get("content-disposition");
            if (contentDispositionHeader == null) {
                throw new RuntimeException("[MultipartForm.of()] content-disposition header not found]");
            }

            if (contentDispositionHeader.value() == null || !contentDispositionHeader.value().equals("form-data")) {
                throw new RuntimeException("[MultipartForm.of()] Content-Disposition header value must be form-data");
            }

            String fileName = getFileName(contentDispositionHeader.params());
            String name = getPartName(contentDispositionHeader.params());

            return new Part(headers, name, fileName, data);
        }

        private static String getFileName(Map<String, String> param) {
            String fileName = param.getOrDefault("filename", UUID.randomUUID().toString());
            if (fileName.startsWith("\"") && fileName.endsWith("\"")) {
                return fileName.substring(1, fileName.length() - 1);
            }
            return fileName;
        }

        private static String getPartName(Map<String, String> param) {
            String name = param.get("name");
            if (name == null) {
                throw new RuntimeException("[MultipartForm] Content-Disposition header value must have 'name' parameter");
            }
            if (name.startsWith("\"")  && name.endsWith("\"")) {
                return name.substring(1, name.length() - 1);
            }
            return name;
        }
    }
}
