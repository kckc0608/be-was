package webserver.core.handler;

import webserver.model.HttpMethod;
import webserver.model.Request;
import webserver.model.Response;

public abstract class AbstractHandler implements Handler {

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
