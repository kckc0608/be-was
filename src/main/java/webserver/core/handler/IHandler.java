package webserver.core.handler;

import webserver.model.http.Request;
import webserver.model.http.Response;

import java.lang.reflect.Type;

public interface IHandler<T> {
    Response handle(Request<T> request);
    Type getBodyType();
}
