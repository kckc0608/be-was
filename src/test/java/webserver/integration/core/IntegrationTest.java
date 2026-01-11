package webserver.integration.core;

import db.Database;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import webserver.fixture.HttpRequestFixture;
import webserver.model.http.Cookie;
import webserver.util.CookieParser;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@ExtendWith(TestServerApplicationExtension.class)
public class IntegrationTest {

    protected String sessionKey;
    protected HttpClient httpClient = HttpClient.newHttpClient();

    @BeforeEach
    void setup() throws IOException, InterruptedException {
        Database.clear();
        User user = new User("test", "test", "test", "test@test.com");
        Database.addUser(user);
        HttpResponse<String> loginResponse = httpClient.send(
                HttpRequestFixture.LOGIN_REQUEST("test", "test"),
                HttpResponse.BodyHandlers.ofString());
        Cookie cookie = CookieParser.parseCookie(loginResponse.headers().firstValue("Set-Cookie").get());
        sessionKey = cookie.value();
    }

    protected HttpResponse<String> sendRequest(HttpRequest request) throws IOException, InterruptedException {
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
