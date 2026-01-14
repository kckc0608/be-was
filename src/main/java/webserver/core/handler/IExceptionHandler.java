package webserver.core.handler;

import webserver.model.http.response.Response;

public interface IExceptionHandler {

    Response handleException(Exception ex);
}
