package webserver.core.handler;

import webserver.model.http.Request;
import webserver.model.http.Response;

public interface IHandler<T> {
    Response handle(Request<T> request);
}
