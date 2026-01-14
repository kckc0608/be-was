package webserver.constant;

public class WebServerConstant {
    public static final int DEFAULT_PORT = 8080;
    public static final int DEFAULT_DB_PORT = 8082;
    public static final String DEFAULT_HTTP_VERSION = "HTTP/1.1";
    public static final String STATIC_RESOURCE_PATH = "src/main/resources/static";
    public static final String INIT_SQL_PATH = "src/main/resources/sql";
    public static final long SESSION_TIMEOUT = 60000L;
    public static final String COOKIE_SESSION_KEY = "sessionKey";
    public static final String DEFAULT_HANDLER_PACKAGE_NAME = "handler";

    // Database
    public static final String DATABASE_HOST = "jdbc:h2:mem:db;DB_CLOSE_DELAY=-1;MODE=MySQL";
    public static final String DATABASE_USER = "sa";
    public static final String DATABASE_PASSWORD = "";
}
