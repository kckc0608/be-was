package webserver;

import webserver.model.Request;
import webserver.model.RequestLine;
import webserver.model.Response;
import webserver.util.HttpRequestParser;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class HttpMessageConvertor {

    public static Request convertBytesToRequest(InputStream in) throws IOException {
        RequestLine requestLine = HttpRequestParser.parseRequestLine(in);
        Map<String, String> headers = HttpRequestParser.parseHeaders(in);
        String body = HttpRequestParser.parseRequestBody(in, headers.get("content-length"));
        return Request.of(requestLine, headers, body);
    }

    public static void convertResponseToByte(DataOutputStream dos, Response response) throws IOException {
        dos.writeBytes(response.getHttpVersion()
                + " " + response.getStatusCode().getStatusCode()
                + " " + response.getStatusCode().name()
                + " \r\n"
        );
        for (var header : response.getHeaders().entrySet()) {
            dos.writeBytes(header.getKey() + ": " + header.getValue() + "\r\n");
        }
        dos.writeBytes("\r\n");
        dos.write(response.getBody(), 0, response.getBody().length);
    }
}
