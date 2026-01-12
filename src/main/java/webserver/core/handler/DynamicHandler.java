package webserver.core.handler;

import webserver.model.http.Request;
import webserver.model.http.Response;

public abstract class DynamicHandler<T> extends AbstractHandler<T> {

    public abstract String getHandlingPath();

    @Override
    protected Response get(Request<T> request) {
        return super.get(request);
    }

    @Override
    protected Response post(Request<T> request) {
        return super.post(request);
    }
}
