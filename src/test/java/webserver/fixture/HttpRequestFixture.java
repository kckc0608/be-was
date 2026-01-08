package webserver.fixture;

import java.net.URI;
import java.net.http.HttpRequest;

import static webserver.common.TestConstant.TEST_HOST;
import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;

public class HttpRequestFixture {

    public static HttpRequest LOGIN_REQUEST(String username, String password) {
        String formData = "username=" + username + "&password=" + password;
        return HttpRequest.newBuilder(URI.create(TEST_HOST + "/user/login"))
                .POST(HttpRequest.BodyPublishers.ofString(formData))
                .build();
    }

    public static HttpRequest LOGOUT_REQUEST(String sessionKey) {
        return HttpRequest.newBuilder(URI.create(TEST_HOST + "/user/logout"))
                .header("Cookie", COOKIE_SESSION_KEY + "=" + sessionKey)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
    }
}
