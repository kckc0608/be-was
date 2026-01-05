package webserver.util;

import webserver.model.HttpMethod;
import webserver.model.RequestHeader;
import webserver.model.RequestLine;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequestParser {

    private static final String HEADER_SPLITTER = ":";

    public static RequestHeader parseRequestHeader(BufferedReader br) throws IOException {
        RequestLine requestLine = parseRequestLine(br.readLine());
        Map<String, String> headers = parseHeaders(br);
        return RequestHeader.of(requestLine, headers);
    }

    public static String parseRequestBody(BufferedReader br) throws IOException {
        // TODO : implement
        return null;
    }

    /**
     * request line 문자열을 받아서 RequestLine 객체로 파싱합니다.
     * @param line request line
     * @return RequestLine
     */
    private static RequestLine parseRequestLine(String line) {
        String[] tokens = line.split(" ");
        if (tokens.length != 3) {
            throw new IllegalArgumentException("Invalid request line: " + line);
        }
        HttpMethod method = HttpMethod.valueOf(tokens[0]);
        String url = tokens[1];
        String httpVersion = tokens[2];

        return RequestLine.of(method, url, httpVersion);
    }

    /**
     * buffered reader 에서 데이터를 읽어 request headers 맵 객체로 파싱합니다.
     * @param br request raw 데이터를 읽어들일 버퍼
     * @return header map
     * @throws IOException buffered reader 에서 발생하는 에러
     */
    private static Map<String, String> parseHeaders(BufferedReader br) throws IOException {
        Map<String, String> headers = new HashMap<>();
        while (true) {
            String line = br.readLine();
            if (line == null || line.isEmpty()) {
                break;
            }

            Map.Entry<String, String> header = parseHeaderEntry(line);
            headers.put(header.getKey(), header.getValue());
        }

        return headers;
    }

    private static Map.Entry<String, String> parseHeaderEntry(String line) {
        int splitterIndex = line.indexOf(HEADER_SPLITTER);

        if (splitterIndex == -1) {
            throw new IllegalArgumentException("Invalid request header line: " + line);
        }

        String headerName = line.substring(0, splitterIndex).toLowerCase().trim();
        String headerValue = line.substring(splitterIndex + 1).trim();

        return Map.entry(headerName, headerValue);
    }
}
