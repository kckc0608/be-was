package webserver.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.exception.CustomException;
import webserver.model.Response;

import java.util.HashMap;

import static webserver.constant.WebServerConstant.DEFAULT_HTTP_VERSION;

public class ExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(ExceptionHandler.class);

    private static ExceptionHandler instance;

    private ExceptionHandler() {}

    public static ExceptionHandler getInstance() {
        if (instance == null) {
            instance = new ExceptionHandler();
        }
        return instance;
    }

    public Response handleCustomException(CustomException ex) {
        logger.error(ex.getMessage(), ex);
        return Response.of(
                DEFAULT_HTTP_VERSION,
                ex.getErrorCode().getStatusCode(),
                new HashMap<>(),
                ex.getErrorCode().getMessage().getBytes()
        );
    }

    public Response handleException(Exception ex) {
        logger.error(ex.getMessage(), ex);
        return Response.internalServerError(ex.getMessage());
    }
}
