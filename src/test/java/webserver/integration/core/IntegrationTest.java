package webserver.integration.core;

import db.UserDatabase;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import webserver.core.ApplicationContext;
import webserver.fixture.HttpRequestFixture;
import webserver.model.http.response.Cookie;
import webserver.util.CookieParser;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@ExtendWith(TestServerApplicationExtension.class)
public class IntegrationTest {

    protected UserDatabase userDatabase;
    protected String sessionKey;
    protected HttpClient httpClient = HttpClient.newHttpClient();

    @BeforeEach
    void setup() throws IOException, InterruptedException {
        userDatabase = ApplicationContext.getObjectFromContainer(UserDatabase.class);
        userDatabase.clear();
        User user = new User("test", "test", "test", "test@test.com");
        userDatabase.addUser(user);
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
