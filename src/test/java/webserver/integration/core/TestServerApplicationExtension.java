package webserver.integration.core;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import webserver.WebServer;

import java.util.concurrent.atomic.AtomicBoolean;

import static webserver.common.TestConstant.TEST_PORT;

public class TestServerApplicationExtension implements BeforeAllCallback {

    private static AtomicBoolean started = new AtomicBoolean(false);
    private Thread thread;

    @Override
    public void beforeAll(ExtensionContext extensionContext) {
        if (started.compareAndSet(false, true)) {
            thread = new Thread(() -> {
                try {
                    WebServer.main(new String[]{TEST_PORT.toString()});
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            thread.setDaemon(true);
            thread.start();
        }
    }
//
//    @Override
//    public void afterAll(ExtensionContext extensionContext) {
//        thread.interrupt();
//    }
}
