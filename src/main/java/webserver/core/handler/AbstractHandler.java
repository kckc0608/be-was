package webserver.core.handler;

import webserver.model.http.HttpMethod;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public abstract class AbstractHandler<T> implements IHandler<T> {

    private final Type bodyType;

    protected AbstractHandler() {
        this.bodyType = ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
        System.out.println("body type: " + bodyType);
    }

    @Override
    public final Response handle(Request<T> request) {
        HttpMethod httpMethod = request.httpMethod();

        return switch (httpMethod) {
            case GET -> get(request);
            case POST -> post(request);
            default -> methodNotAllowed(request);
        };
    }

    @Override
    public final Type getBodyType() {
        return bodyType;
    }

    protected Response get(Request<T> request) {
        return methodNotAllowed(request);
    }

    protected Response post(Request<T> request) {
        return methodNotAllowed(request);
    }

    private Response methodNotAllowed(Request<T> request) {
        return Response.methodNotAllowed(request);
    }
}
