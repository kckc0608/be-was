package webserver.core.handler;

import webserver.model.http.Request;
import webserver.model.http.Response;

public interface IHandler {
    Response handle(Request request);
}
