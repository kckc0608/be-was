package handler;

import model.User;
import view.error.NotFoundView;
import security.AuthenticationManager;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.model.http.request.Request;
import webserver.model.http.response.Response;
import webserver.util.StaticResourceUtil;

@Handler
public class NotFoundPageHandler extends DynamicHandler<Void> {

    @Override
    public String getHandlingPath() {
        return "/404-not-found";
    }

    @Override
    protected Response get(Request<Void> request) {
        User currentUser = AuthenticationManager.getAuthentication(request).orElse(null);

        String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(".html");
        String page = NotFoundView.render(currentUser);
        return Response.ok(request, mimeType, page.getBytes());
    }
}
