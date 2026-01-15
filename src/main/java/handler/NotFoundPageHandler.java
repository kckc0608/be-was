package handler;

import view.error.NotFoundView;
import webserver.auth.AuthenticationManager;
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
        boolean isLoggedIn = AuthenticationManager.isAuthenticated(request);

        String mimeType = StaticResourceUtil.convertFileExtensionToMIMEType(".html");
        String page = NotFoundView.render(isLoggedIn);
        return Response.ok(request, mimeType, page.getBytes());
    }
}
