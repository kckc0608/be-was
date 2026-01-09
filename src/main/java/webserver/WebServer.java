package webserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import handler.HomePageHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.ApplicationContext;
import webserver.core.ExceptionHandlerMapper;
import webserver.core.HandlerMapper;
import webserver.core.RequestHandler;
import exception.ExceptionHandler;
import handler.LoginHandler;
import handler.LogoutHandler;
import webserver.core.handler.StaticResourceHandler;
import handler.UserCreateHandler;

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
    // TODO : 호출 순서에 따라서 NPE 가 나기도 함 => 의존성 순서에 상관없이 처리가 되도록 개선 필요
    private static void initContainer() {
        // handler
        ApplicationContext.addObject(UserCreateHandler.getInstance());
        ApplicationContext.addObject(LoginHandler.getInstance());
        ApplicationContext.addObject(LogoutHandler.getInstance());
        ApplicationContext.addObject(HomePageHandler.getInstance());

        // core component
        ApplicationContext.addObject(StaticResourceHandler.getInstance());
        ApplicationContext.addObject(HandlerMapper.getInstance());
        ApplicationContext.addObject(ExceptionHandler.getInstance());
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
