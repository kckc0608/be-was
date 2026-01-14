package webserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import config.AppConfig;
import db.UserDatabase;
import model.User;
import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.config.WebServerConfig;
import webserver.core.ApplicationContext;
import webserver.core.AuthenticationGate;
import webserver.core.ExceptionHandlerMapper;
import webserver.core.HandlerMapper;
import webserver.core.RequestProcessor;

import static webserver.constant.WebServerConstant.DATABASE_HOST;
import static webserver.constant.WebServerConstant.DATABASE_PASSWORD;
import static webserver.constant.WebServerConstant.DATABASE_USER;
import static webserver.constant.WebServerConstant.DEFAULT_DB_PORT;
import static webserver.constant.WebServerConstant.DEFAULT_PORT;

public class WebServer {
    private static final Logger logger = LoggerFactory.getLogger(WebServer.class);
    private static final ExecutorService executor = Executors.newCachedThreadPool();
    private static final List<Class<?>> configClasses = new ArrayList<>(List.of(WebServerConfig.class));

    public static void main(String args[]) throws Exception {
        int serverPort = getServerPort(args);
        int databasePort = getDatabasePrt(args);

        startDatabaseServer(databasePort);

        configClasses.add(AppConfig.class); // TODO : Config 도 자동으로 찾아서 가져오도록 만들기
        ApplicationContext.initContainer(configClasses);

        // TEST
        setData();

        startServer(serverPort);
    }

    private static int getServerPort(String args[]) {
        if (args == null || args.length == 0) {
            return DEFAULT_PORT;
        }
        return Integer.parseInt(args[0]);
    }

    private static int getDatabasePrt(String args[]) {
        if (args == null || args.length < 2) {
            return DEFAULT_DB_PORT;
        }
        return Integer.parseInt(args[1]);
    }

    private static void startDatabaseServer(int port) throws SQLException {
        Server.createWebServer("-webPort", String.valueOf(port)).start();
        try (Connection connection = DriverManager.getConnection(DATABASE_HOST, DATABASE_USER, DATABASE_PASSWORD)) {
            initSchema(connection);
        }
    }

    private static void initSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS post (
                    post_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                    content TEXT,
                    like_count BIGINT NOT NULL DEFAULT 0
                );
            
                CREATE TABLE IF NOT EXISTS comment (
                    comment_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                    content TEXT,
                    post_id BIGINT NOT NULL,
                    CONSTRAINT fk_comment_post FOREIGN KEY(post_id) REFERENCES post(post_id)
                );
            """);
        }
    }

    private static void startServer(int port) throws IOException {
        // 서버소켓을 생성한다. 웹서버는 기본적으로 8080번 포트를 사용한다.
        try (ServerSocket listenSocket = new ServerSocket(port)) {
            logger.info("Web Application Server started {} port.", port);

            // 클라이언트가 연결될때까지 대기한다.
            Socket connection;
            while ((connection = listenSocket.accept()) != null) {
                executor.execute(new RequestProcessor(
                        connection,
                        ApplicationContext.getObjectFromContainer(HandlerMapper.class),
                        ApplicationContext.getObjectFromContainer(ExceptionHandlerMapper.class),
                        ApplicationContext.getObjectFromContainer(AuthenticationGate.class)));
            }
        }
    }

    private static void setData() {
        UserDatabase userDatabase = ApplicationContext.getObjectFromContainer(UserDatabase.class);
        userDatabase.addUser(new User("test", "1234", "test", "test@naver.com"));
    }
}
