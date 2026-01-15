package exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.IExceptionHandler;
import webserver.model.http.StatusCode;
import webserver.model.http.request.RequestHeader;
import webserver.model.http.response.Response;

public class ExceptionHandler implements IExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(ExceptionHandler.class);

    public Response handleCustomException(CustomException ex) {
        logger.error(ex.getMessage(), ex);
        if (ex.getErrorCode().getStatusCode().equals(StatusCode.NOT_FOUND)) {
            return Response.redirect((RequestHeader) null, "/404-not-found").build();
        }
        return Response.of(ex.getErrorCode().getStatusCode(), ex.getErrorCode().getMessage().getBytes());
    }

    public Response handleException(Exception ex) {
        logger.error(ex.getMessage(), ex);
        return Response.internalServerError(ex.getMessage());
    }
}
