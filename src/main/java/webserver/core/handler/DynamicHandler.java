package webserver.core.handler;

import webserver.model.http.HttpMethod;
import webserver.model.http.Request;
import webserver.model.http.Response;

public abstract class DynamicHandler implements Handler {

    public abstract String getHandlingPath();

    @Override
    public final Response handle(Request request) {
        HttpMethod httpMethod = request.httpMethod();

        return switch (httpMethod) {
            case GET -> get(request);
            case POST -> post(request);
            default -> methodNotAllowed(request);
        };
    }

    protected Response get(Request request) {
        return methodNotAllowed(request);
    }

    protected Response post(Request request) {
        return methodNotAllowed(request);
    }

    private Response methodNotAllowed(Request request) {
        return Response.methodNotAllowed(request);
    }
}
