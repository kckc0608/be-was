package webserver.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.model.http.Cookie;
import webserver.model.http.Request;
import webserver.model.http.RequestLine;
import webserver.model.http.Response;
import webserver.util.HttpRequestParser;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class HttpMessageConvertor {

    private static final Logger logger = LoggerFactory.getLogger(HttpMessageConvertor.class);

    public static Request<?> convertBytesToRequest(InputStream in) throws IOException {
        RequestLine requestLine = HttpRequestParser.parseRequestLine(in);
        Map<String, String> headers = HttpRequestParser.parseHeaders(in);
        Map<String, String> cookies = HttpRequestParser.parseCookies(headers);
        String body = HttpRequestParser.parseRequestBody(in, headers.get("content-length"));

        Request<?> request = Request.of(requestLine, headers, cookies, body);
        logger.debug("[HttpMessageConvertor] converted request : {}", request);
        return request;
    }

    public static void convertResponseToByte(DataOutputStream dos, Response response) throws IOException {
        convertStatusLineToByte(dos, response);
        convertHeadersToByte(dos, response.getHeaders());
        convertCookiesToByte(dos, response.getCookies());
        dos.writeBytes("\r\n");
        dos.write(response.getBody(), 0, response.getBody().length);
    }

    private static void convertStatusLineToByte(DataOutputStream dos, Response response) throws IOException {
        dos.writeBytes(response.getHttpVersion()
                + " " + response.getStatusCode().getStatusCode()
                + " " + response.getStatusCode().name()
                + " \r\n"
        );
    }

    private static void convertHeadersToByte(DataOutputStream dos, Map<String, String> headers) throws IOException {
        for (var header : headers.entrySet()) {
            dos.writeBytes(header.getKey() + ": " + header.getValue() + "\r\n");
        }
    }

    private static void convertCookiesToByte(DataOutputStream dos, Map<String, Cookie> cookies) throws IOException {
        for (var cookieEntry : cookies.entrySet()) {
            Cookie cookie = cookieEntry.getValue();
            dos.writeBytes("Set-Cookie: " + cookie.name() + "=" + cookie.value());
            if (cookie.expires() != null) {
                dos.writeBytes("; Expires=" + cookie.expires());
            }
            if (cookie.maxAge() != null) {
                dos.writeBytes("; Max-Age=" + cookie.maxAge());
            }
            if (cookie.domain() != null) {
                dos.writeBytes("; Domain=" + cookie.domain());
            }
            if (cookie.path() != null) {
                dos.writeBytes("; Path=" + cookie.path());
            }
            if (cookie.isSecure()) {
                dos.writeBytes("; Secure");
            }
            if (cookie.isHttpOnly()) {
                dos.writeBytes("; HttpOnly");
            }
            dos.writeBytes("\r\n");
        }
    }
}
