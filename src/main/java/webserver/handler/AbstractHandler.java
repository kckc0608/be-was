package webserver.handler;

import webserver.model.HttpMethod;
import webserver.model.RequestHeader;
import webserver.model.Response;

public abstract class AbstractHandler implements Handler {

    @Override
    public final Response handle(RequestHeader requestHeader) {
        HttpMethod httpMethod = requestHeader.requestLine().httpMethod();

        return switch (httpMethod) {
            case GET -> get(requestHeader);
            case POST -> post(requestHeader);
            default -> methodNotAllowed(requestHeader);
        };
    }

    protected Response get(RequestHeader requestHeader) {
        return methodNotAllowed(requestHeader);
    }

    protected Response post(RequestHeader requestHeader) {
        return methodNotAllowed(requestHeader);
    }

    private Response methodNotAllowed(RequestHeader requestHeader) {
        return Response.methodNotAllowed(requestHeader);
    }
}
