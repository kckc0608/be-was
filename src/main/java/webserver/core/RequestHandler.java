package webserver.core;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.IHandler;
import webserver.model.http.Request;
import webserver.model.http.Response;
import webserver.util.UrlParser;

public class RequestHandler implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(RequestHandler.class);

    private final HandlerMapper handlerMapper;
    private final ExceptionHandlerMapper exceptionHandlerMapper;

    private Socket connection;

    public RequestHandler(Socket connectionSocket,
                          HandlerMapper handlerMapper,
                          ExceptionHandlerMapper exceptionHandlerMapper) {
        this.connection = connectionSocket;
        this.handlerMapper = handlerMapper;
        this.exceptionHandlerMapper = exceptionHandlerMapper;
    }

    public void run() {
        logger.debug("New Client Connect! Connected IP : {}, Port : {}", connection.getInetAddress(),
                connection.getPort());

        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            Request request = HttpMessageConvertor.convertBytesToRequest(in);
            Response response = process(request);
            sendResponse(out, response);
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private Response process(Request request) throws IOException {
        try {
            IHandler handler = handlerMapper.getHandler(UrlParser.getPath(request.uri()));
            return handler.handle(request);
        } catch (Exception ex) {
            return exceptionHandlerMapper.handleException(ex);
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
