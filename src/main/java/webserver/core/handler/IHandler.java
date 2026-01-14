package webserver.core.handler;

import webserver.model.http.request.Request;
import webserver.model.http.response.Response;

import java.lang.reflect.Type;

public interface IHandler<T> {
    Response handle(Request<T> request);
    Type getBodyType();
}
