package webserver.integration.core;

import db.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import java.net.http.HttpClient;

@ExtendWith(TestServerApplicationExtension.class)
public class IntegrationTest {

    @BeforeEach
    void setup() {
        Database.clear();
    }

    protected HttpClient httpClient = HttpClient.newHttpClient();
}
