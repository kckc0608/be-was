package handler;

import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.Request;
import webserver.model.http.Response;

@Handler
public class PostCreateHandler extends DynamicHandler {

    @Override
    public String getHandlingPath() {
        return "/post/create";
    }

    @Override
    protected Response post(Request request) {

        return super.post(request);
    }
}
