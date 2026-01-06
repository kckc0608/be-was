package webserver.integration;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import webserver.WebServer;

import java.util.concurrent.atomic.AtomicBoolean;

public class TestServerApplicationExtension implements BeforeAllCallback, AfterAllCallback {

    private static AtomicBoolean started = new AtomicBoolean(false);
    private Thread thread;

    protected static final String TEST_PORT = "9090";

    @Override
    public void beforeAll(ExtensionContext extensionContext) {
        if (started.compareAndSet(false, true)) {
            thread = new Thread(() -> {
                try {
                    WebServer.main(new String[]{TEST_PORT});
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            thread.start();
        }
    }

    @Override
    public void afterAll(ExtensionContext extensionContext) {
        thread.interrupt();
    }
}
