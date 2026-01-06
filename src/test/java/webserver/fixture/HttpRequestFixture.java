package webserver.fixture;

import java.net.URI;
import java.net.http.HttpRequest;

import static webserver.common.TestConstant.TEST_HOST;

public class HttpRequestFixture {

    public static HttpRequest LOGIN_REQUEST(String username, String password) {
        String formData = "username=" + username + "&password=" + password;
        return HttpRequest.newBuilder(URI.create(TEST_HOST + "/user/login"))
                .POST(HttpRequest.BodyPublishers.ofString(formData))
                .build();
    }
}
