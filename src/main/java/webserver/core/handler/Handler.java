package webserver.core.handler;

import webserver.model.http.Request;
import webserver.model.http.Response;

public interface Handler {
    Response handle(Request request);
}
