package webserver;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.handler.Handler;
import webserver.model.RequestHeader;
import webserver.model.Response;

public class RequestHandler implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(RequestHandler.class);
    private static final HandlerMapper handlerMapper = HandlerMapper.getInstance();

    private Socket connection;

    public RequestHandler(Socket connectionSocket) {
        this.connection = connectionSocket;
    }

    public void run() {
        logger.debug("New Client Connect! Connected IP : {}, Port : {}", connection.getInetAddress(),
                connection.getPort());

        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            RequestHeader requestHeader = parseRequestHeader(in);
            logger.debug(requestHeader.toString());
            Handler handler = handlerMapper.getHandler(requestHeader.url());
            Response response = handler.handle(requestHeader);
            sendResponse(out, response,
                    // For Test
                    requestHeader);
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }

    private RequestHeader parseRequestHeader(InputStream in) throws IOException {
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
                    headers.put(tokens[0], tokens[1].trim());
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

    private Map<String, String> parseRequestParams(String url) {
        Map<String, String> params = new HashMap<>();
        String queryString = url.substring(url.indexOf('?'));
        String[] queryPairs = queryString.split("&");
        for (String pair : queryPairs) {
            String[] keyValue = pair.split("=");
            params.put(keyValue[0], keyValue[1]);
        }

        return params;
    }

    private void response200Header(DataOutputStream dos, String contentType, int lengthOfBodyContent) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            dos.writeBytes("Content-Type: " + contentType + "\r\n");
            dos.writeBytes("Content-Length: " + lengthOfBodyContent + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }

    private String convertFileExtensionToMIMEType(String fileName) {
        String[] tokens = fileName.split("\\.");
        return switch(tokens[tokens.length-1]) {
            case "css" -> "text/css";
            case "svg" -> "image/svg+xml";
            case "ico" -> "image/x-icon";
            case "html" -> "text/html;charset=utf-8";
            default -> "text/plain";
        };
    }

    private void responseBody(DataOutputStream dos, byte[] body) {
        try {
            dos.write(body, 0, body.length);
            dos.flush();
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }

    private byte[] getStaticResource(String resourcePath) {
        File file = new File("src/main/resources/static" + resourcePath);
        try (FileInputStream fis = new FileInputStream(file)) {
            return fis.readAllBytes();
        } catch (IOException e) {
            logger.error(e.getMessage());
            return "static resources not found".getBytes();
        }
    }

    private void sendResponse(OutputStream outputStream, Response response,
                              // TEST
                              RequestHeader requestHeader) {
        DataOutputStream dos = new DataOutputStream(outputStream);
        String contentType = convertFileExtensionToMIMEType(requestHeader.url());
        byte[] body = getStaticResource(requestHeader.url());
        response200Header(dos, contentType, body.length);
        responseBody(dos, body);
    }
}
