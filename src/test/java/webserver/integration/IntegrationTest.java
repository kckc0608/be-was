package webserver.integration;

import org.junit.jupiter.api.extension.ExtendWith;

import java.net.http.HttpClient;

@ExtendWith(TestServerApplicationExtension.class)
public class IntegrationTest {

    protected static final String TEST_HOST = "http://localhost:9090";
    protected HttpClient httpClient = HttpClient.newHttpClient();
}
