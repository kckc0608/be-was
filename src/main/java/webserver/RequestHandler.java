package webserver;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.handler.Handler;
import webserver.model.RequestHeader;
import webserver.model.Response;
import webserver.util.HttpMessageConvertor;
import webserver.util.UrlParser;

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
            RequestHeader requestHeader = HttpMessageConvertor.convertBytesToRequest(in);
            logger.debug(requestHeader.toString());

            Handler handler = handlerMapper.getHandler(UrlParser.getPath(requestHeader.requestLine().uri()));
            Response response = handler.handle(requestHeader);
            sendResponse(out, response);
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }

    private void sendResponse(OutputStream outputStream, Response response) {
        try {
            DataOutputStream dos = new DataOutputStream(outputStream);
            HttpMessageConvertor.convertResponseToByte(dos, response);
            dos.flush();
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }
}
