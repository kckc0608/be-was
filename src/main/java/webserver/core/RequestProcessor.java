package webserver.core;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import security.AuthenticationGate;
import webserver.core.handler.IHandler;
import webserver.core.mapper.ExceptionHandlerMapper;
import webserver.core.mapper.HandlerMapper;
import webserver.model.http.request.Request;
import webserver.model.http.request.RequestHeader;
import webserver.model.http.response.Response;
import webserver.util.HttpRequestParser;
import webserver.util.UrlParser;

public class RequestProcessor implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(RequestProcessor.class);

    private final Socket connection;
    private final HandlerMapper handlerMapper;
    private final ExceptionHandlerMapper exceptionHandlerMapper;
    private final AuthenticationGate authenticationGate;

    public RequestProcessor(Socket connectionSocket,
                            HandlerMapper handlerMapper,
                            ExceptionHandlerMapper exceptionHandlerMapper,
                            AuthenticationGate authenticationGate) {
        this.connection = connectionSocket;
        this.handlerMapper = handlerMapper;
        this.authenticationGate = authenticationGate;
        this.exceptionHandlerMapper = exceptionHandlerMapper;
    }

    public void run() {
        logger.debug("New Client Connect! Connected IP : {}, Port : {}", connection.getInetAddress(),
                connection.getPort());

        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            RequestHeader header = HttpRequestParser.parseRequestHeader(in);
            IHandler<?> handler = handlerMapper.getHandler(UrlParser.getPath(header.requestLine().uri()));

            Response response = authenticationGate.block(header).orElse(process(in, handler, header));
            sendResponse(out, response);
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private <T> Response process(InputStream in, IHandler<T> handler, RequestHeader header) throws IOException {
        try {
            T body = HttpRequestParser.parseRequestBody(in, header, handler.getBodyType());
            Request<T> request = Request.of(header, body);
            return handler.handle(request);
        } catch (Exception ex) {
            return exceptionHandlerMapper.handleException(ex);
        }
    }

    private void sendResponse(OutputStream outputStream, Response response) {
        try {
            DataOutputStream dos = new DataOutputStream(outputStream);
            HttpResponseWriter.writeResponse(dos, response);
            dos.flush();
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }
}
