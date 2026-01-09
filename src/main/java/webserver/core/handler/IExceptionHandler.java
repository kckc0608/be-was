package webserver.core.handler;

import webserver.model.http.Response;

public interface IExceptionHandler {

    Response handleException(Exception ex);
}
