package webserver.util;

import webserver.model.RequestHeader;
import webserver.model.Response;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class HttpMessageConvertor {

    public static RequestHeader convertBytesToRequest(InputStream in) throws IOException {
        InputStreamReader isr = new InputStreamReader(in);
        BufferedReader br = new BufferedReader(isr);
        String method = "", url = "", httpVersion = "";
        Map<String, String> headers = new HashMap<>();
        boolean isHeaderFound = false;
        boolean isReadAll = false;
        while (true) {
            if (isReadAll) {
                break;
            }
            String line = br.readLine();
            if (line == null) {
                break;
            }
            if (!isHeaderFound && line.isBlank()) {
                isHeaderFound = true;
            }
            if (isHeaderFound) {
                isReadAll = !headers.containsKey("Content-Length");
            }
            if (!isHeaderFound) {
                if (line.contains(":")) {
                    String[] tokens = line.split(":");
                    headers.put(tokens[0].trim(), tokens[1].trim());
                } else {
                    String[] tokens = line.split(" ");
                    method = tokens[0];
                    url = tokens[1];
                    httpVersion = tokens[2];
                }
            }
        }

        return RequestHeader.of(method, url, httpVersion, headers);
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
