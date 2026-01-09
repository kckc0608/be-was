package exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.IExceptionHandler;
import webserver.model.http.Response;

public class ExceptionHandler implements IExceptionHandler {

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
        return Response.of(ex.getErrorCode().getStatusCode(), ex.getErrorCode().getMessage().getBytes());
    }

    public Response handleException(Exception ex) {
        logger.error(ex.getMessage(), ex);
        return Response.internalServerError(ex.getMessage());
    }
}
