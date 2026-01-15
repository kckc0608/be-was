package webserver.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.mapper.HttpMessageConvertor;
import webserver.model.http.HttpHeader;
import webserver.model.http.HttpMethod;
import webserver.model.http.request.RequestHeader;
import webserver.model.http.request.RequestLine;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class HttpRequestParser {

    private static final String HEADER_LINE_SPLITTER = "\r\n";
    private static final String HEADER_SPLITTER = ":";
    private static final String COOKIE_SPLITTER = "; ";
    private static final String COOKIE_KEY_VALUE_SPLITTER = "=";
    private static final Logger logger = LoggerFactory.getLogger(HttpRequestParser.class);

    public static RequestHeader parseRequestHeader(InputStream in) throws IOException {
        RequestLine requestLine = HttpRequestParser.parseRequestLine(in);
        Map<String, String> headers = HttpRequestParser.parseHeaders(in);
        Map<String, String> cookies = HttpRequestParser.parseCookies(headers);

        RequestHeader requestHeader = new RequestHeader(requestLine, headers, cookies);
        logger.debug("[HttpRequestParser] converted request : {}", requestHeader);
        return requestHeader;
    }

    public static <T> T parseRequestBody(InputStream in, RequestHeader header, Type bodyType) {
        String rawContentLength = header.headers().get("content-length");
        return parseContentLength(rawContentLength).map(length -> {
            try {
                byte[] rawData = in.readNBytes(length);
                HttpMessageConvertor<T> convertor = new HttpMessageConvertor<>();
                return convertor.convert(header, rawData, bodyType);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).orElse(null);
    }

    /**
     * request line 문자열을 받아서 RequestLine 객체로 파싱합니다.
     * @param in request line 을 읽어들일 스트림
     * @return RequestLine
     */
    private static RequestLine parseRequestLine(InputStream in) throws IOException {
        String line = readLine(in);
        String[] tokens = line.split(" ");
        if (tokens.length != 3) {
            throw new IllegalArgumentException("Invalid request line: " + line);
        }
        HttpMethod method = HttpMethod.valueOf(tokens[0]);
        String url = URLDecoder.decode(tokens[1], StandardCharsets.UTF_8);
        String httpVersion = tokens[2];

        return RequestLine.of(method, url, httpVersion);
    }

    /**
     * buffered reader 에서 데이터를 읽어 request headers 맵 객체로 파싱합니다.
     * @param in request raw 데이터를 읽어들일 스트림
     * @return header map
     * @throws IOException buffered reader 에서 발생하는 에러
     */
    private static Map<String, String> parseHeaders(InputStream in) throws IOException {
        Map<String, String> headers = new HashMap<>();
        while (true) {
            String line = readLine(in);
            if (line == null || line.isEmpty()) {
                break;
            }

            Map.Entry<String, String> header = parseHeaderEntry(line);
            headers.put(header.getKey(), header.getValue());
        }

        return headers;
    }

    public static Map<String, HttpHeader> parseHeaders(String rawHeader) {
        return Arrays.stream(rawHeader.split(HEADER_LINE_SPLITTER)).map(header -> {
            Map.Entry<String, String> headerEntry = parseHeaderEntry(header);
            return parseHeaderValue(headerEntry.getKey(), headerEntry.getValue());
        }).collect(Collectors.toMap(HttpHeader::name, headerEntry -> headerEntry));
    }

    private static Map<String, String> parseCookies(Map<String, String> headers) {
        Map<String, String> cookies = new HashMap<>();

        String rawCookies = headers.get("cookie");
        if (rawCookies == null || rawCookies.isEmpty()) {
            return cookies;
        }

        for (String cookie : rawCookies.split(COOKIE_SPLITTER)) {
            String[] tokens = cookie.split(COOKIE_KEY_VALUE_SPLITTER);
            if (tokens.length != 2) {
                throw new IllegalArgumentException("Invalid cookie value: " + cookie);
            }
            cookies.put(tokens[0], tokens[1]);
        }

        return cookies;
    }

    public static Map<String, String> parseFormData(String rawFormData) {
        Map<String, String> formData = new HashMap<>();

        if (!rawFormData.isEmpty()) {
            String[] queryPairs = rawFormData.split("&");
            for (String pair : queryPairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length == 1) {
                    if (pair.startsWith("=")) { // TODO : header value 에 = 가 들어올 수 있음.
                        throw new IllegalArgumentException("Invalid form data key-value pair: " + pair);
                    }
                    formData.put(keyValue[0], "");
                } else {
                    if (keyValue.length != 2) {
                        throw new IllegalArgumentException("Invalid form data key-value pair: " + pair);
                    }
                    formData.put(keyValue[0], keyValue[1]);
                }
            }
        }

        return formData;
    }

    // TODO : Request 헤더 안에 header 를 이 객체로 변환하고 메서드는 private 전환
    public static HttpHeader parseHeaderValue(String headerName, String rawHeaderValue) {
        String[] tokens = Arrays.stream(rawHeaderValue.split(";"))
                .map(String::trim)
                .toArray(String[]::new);

        String headerValue = tokens[0];

        Map<String, String> params = new HashMap<>();
        for (int i = 1; i < tokens.length; i++) {
            String token = tokens[i];
            String[] parameterTokens = tokens[i].split("="); // TODO : header value 에 = 가 들어올 수 있음.
            if (parameterTokens.length != 2) {
                throw new IllegalArgumentException("[HttpRequestParser] Invalid request header param value: " + token);
            }
            params.put(parameterTokens[0].trim(), parameterTokens[1].trim());
        }
        return HttpHeader.of(headerName, headerValue, params);
    }

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int prev = -1;
        int curr;
        while ((curr = in.read()) != -1) {
            if (prev == '\r' && curr == '\n') {
                break;
            }
            if (prev != -1) {
                buffer.write(prev);
            }

            prev = curr;
        }

        return buffer.toString();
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

    private static Optional<Integer> parseContentLength(String contentLength) {
        if (contentLength == null || contentLength.isEmpty()) {
            return Optional.empty();
        }

        try {
            int length = Integer.parseInt(contentLength);

            if (length < 0) {
                throw new IllegalArgumentException("Invalid request content length: " + contentLength);
            }

            return Optional.of(length);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid request content length: " + contentLength);
        }
    }
}
