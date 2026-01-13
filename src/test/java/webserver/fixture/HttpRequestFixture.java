package webserver.fixture;

import webserver.model.http.HttpMethod;

import java.net.URI;
import java.net.http.HttpRequest;

import static webserver.common.TestConstant.TEST_HOST;
import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;

public class HttpRequestFixture {

    public static HttpRequest USER_REGISTRATION_REQUEST(String username, String password, String nickname, String email) {
        StringBuilder formData = new StringBuilder();
        if (username != null) {
            formData.append("username=").append(username);
        }
        if (password != null) {
            if (!formData.isEmpty()) {
                formData.append("&");
            }
            formData.append("password=").append(password);
        }
        if (nickname != null) {
            if (!formData.isEmpty()) {
                formData.append("&");
            }
            formData.append("nickname=").append(nickname);
        }
        if (email != null) {
            if (!formData.isEmpty()) {
                formData.append("&");
            }
            formData.append("email=").append(email);
        }
        return HttpRequest.newBuilder(URI.create(TEST_HOST + "/user/create"))
                .POST(HttpRequest.BodyPublishers.ofString(formData.toString()))
                .build();
    }

    public static HttpRequest LOGIN_REQUEST(String username, String password) {
        StringBuilder formData = new StringBuilder();
        if (username != null) {
            formData.append("username=").append(username);
        }
        if (password != null) {
            if (!formData.isEmpty()) {
                formData.append("&");
            }
            formData.append("password=").append(password);
        }
        return HttpRequest.newBuilder(URI.create(TEST_HOST + "/user/login"))
                .POST(HttpRequest.BodyPublishers.ofString(formData.toString()))
                .build();
    }

    public static HttpRequest LOGOUT_REQUEST(String sessionKey) {
        return HttpRequest.newBuilder(URI.create(TEST_HOST + "/user/logout"))
                .header("Cookie", COOKIE_SESSION_KEY + "=" + sessionKey)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
    }

    public static HttpRequest AUTHENTICATED_POST_LIKE_REQUEST(Long postId, String sessionKey) {
        return HttpRequest.newBuilder(URI.create(TEST_HOST + "/post/like?postId=" + postId))
                .header("Cookie", COOKIE_SESSION_KEY + "=" + sessionKey)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
    }

    public static HttpRequest UNAUTHENTICATED_POST_LIKE_REQUEST(Long postId) {
        return HttpRequest.newBuilder(URI.create(TEST_HOST + "/post/like?postId=" + postId))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
    }

    public static HttpRequest AUTHENTICATED_REQUEST(String sessionKey, HttpMethod method, String path, HttpRequest.BodyPublisher body) {
        return HttpRequest.newBuilder(URI.create(TEST_HOST + path))
                .header("Cookie", COOKIE_SESSION_KEY + "=" + sessionKey)
                .method(method.name(), body)
                .build();
    }
}
