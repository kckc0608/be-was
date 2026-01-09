package webserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.ApplicationContext;
import webserver.core.ExceptionHandlerMapper;
import webserver.core.HandlerMapper;
import webserver.core.RequestHandler;
import webserver.handler.ExceptionHandler;
import webserver.handler.LoginHandler;
import webserver.handler.LogoutHandler;
import webserver.handler.StaticResourceHandler;
import webserver.handler.UserCreateHandler;

import static webserver.constant.WebServerConstant.DEFAULT_PORT;

public class WebServer {
    private static final Logger logger = LoggerFactory.getLogger(WebServer.class);
    private static final ExecutorService executor = Executors.newCachedThreadPool();

    public static void main(String args[]) throws Exception {
        int port = getPort(args);
        initContainer();
        startServer(port);
    }

    private static int getPort(String args[]) {
        if (args == null || args.length == 0) {
            return DEFAULT_PORT;
        }
        return Integer.parseInt(args[0]);
    }

    // TODO : 이 객체 등록 작업을 자동화 할 수는 없을까?
    private static void initContainer() {
        ApplicationContext.addObject(StaticResourceHandler.getInstance());
        ApplicationContext.addObject(UserCreateHandler.getInstance());
        ApplicationContext.addObject(LoginHandler.getInstance());
        ApplicationContext.addObject(LogoutHandler.getInstance());
        ApplicationContext.addObject(ExceptionHandler.getInstance());
        ApplicationContext.addObject(HandlerMapper.getInstance());
        ApplicationContext.addObject(ExceptionHandlerMapper.getInstance());
    }

    private static void startServer(int port) throws IOException {
        // 서버소켓을 생성한다. 웹서버는 기본적으로 8080번 포트를 사용한다.
        try (ServerSocket listenSocket = new ServerSocket(port)) {
            logger.info("Web Application Server started {} port.", port);

            // 클라이언트가 연결될때까지 대기한다.
            Socket connection;
            while ((connection = listenSocket.accept()) != null) {
                executor.execute(new RequestHandler(connection));
            }
        }
    }
}
