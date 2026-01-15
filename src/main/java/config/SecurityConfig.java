package config;

import java.util.HashMap;
import java.util.Map;

import static java.lang.Boolean.TRUE;

public class SecurityConfig {

    private static final Map<String, Boolean> shouldAuthenticated = new HashMap<>();

    static {
        shouldAuthenticated.put("/main", TRUE);
        shouldAuthenticated.put("/main/index.html", TRUE);
        shouldAuthenticated.put("/article", TRUE);
        shouldAuthenticated.put("/article/index.html", TRUE);
        shouldAuthenticated.put("/comment", TRUE);
        shouldAuthenticated.put("/comment/index.html", TRUE);
        shouldAuthenticated.put("/mypage", TRUE);
        shouldAuthenticated.put("/mypage/index.html", TRUE);
    }

    public static Map<String, Boolean> getShouldAuthenticated() {
        return shouldAuthenticated;
    }
}
