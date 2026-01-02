package webserver.handler;

import webserver.model.RequestHeader;
import webserver.model.Response;

public interface Handler {
    Response handle(RequestHeader requestHeader);
}
