package webserver;

import webserver.model.RequestHeader;
import webserver.model.Response;
import webserver.util.HttpRequestParser;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;

public class HttpMessageConvertor {

    public static RequestHeader convertBytesToRequest(InputStream in) throws IOException {
        InputStreamReader isr = new InputStreamReader(in);
        BufferedReader br = new BufferedReader(isr);

        // TODO : request body 를 포함하는 Request 객체를 만들어서 응답
        RequestHeader requestHeader = HttpRequestParser.parseRequestHeader(br);
        return requestHeader;
    }

    public static void convertResponseToByte(DataOutputStream dos, Response response) throws IOException {
        dos.writeBytes(response.header().httpVersion()
                + " " + response.header().statusCode().getStatusCode()
                + " " + response.header().statusCode().name()
                + " \r\n"
        );
        for (Map.Entry<String, String> header : response.header().headers().entrySet()) {
            dos.writeBytes(header.getKey() + ": " + header.getValue() + "\r\n");
        }
        dos.writeBytes("\r\n");
        dos.write(response.body(), 0, response.body().length);
    }
}
