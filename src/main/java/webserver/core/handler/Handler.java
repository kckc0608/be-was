package webserver.core.handler;

import webserver.model.Request;
import webserver.model.Response;

public interface Handler {
    Response handle(Request request);
}
