package webserver.integration;

import org.junit.jupiter.api.extension.ExtendWith;

import java.net.http.HttpClient;

@ExtendWith(TestServerApplicationExtension.class)
public class IntegrationTest {

    protected HttpClient httpClient = HttpClient.newHttpClient();
}
