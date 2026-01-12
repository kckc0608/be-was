package webserver.core.handler;

import webserver.model.http.HttpMethod;
import webserver.model.http.Request;
import webserver.model.http.Response;

public abstract class AbstractHandler<T> implements IHandler<T> {

    @Override
    public final Response handle(Request<T> request) {
        HttpMethod httpMethod = request.httpMethod();

        return switch (httpMethod) {
            case GET -> get(request);
            case POST -> post(request);
            default -> methodNotAllowed(request);
        };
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
