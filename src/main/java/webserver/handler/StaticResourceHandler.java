package webserver.handler;

import webserver.model.RequestHeader;
import webserver.model.Response;

public class StaticResourceHandler implements Handler {

    private static StaticResourceHandler instance;

    private StaticResourceHandler() {}

    public static StaticResourceHandler getInstance() {
        if (instance == null) {
            instance = new StaticResourceHandler();
        }
        return instance;
    }

    @Override
    public Response handle(RequestHeader requestHeader) {
        return null;
    }
}
