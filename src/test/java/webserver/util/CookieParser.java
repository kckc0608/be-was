package webserver.util;

import webserver.model.http.response.Cookie;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CookieParser {

    private CookieParser() {}

    public static Cookie parseCookie(String rawCookie) {
        String[] tokens = rawCookie.split("; ");

        if (rawCookie.isEmpty() || tokens.length <= 0) {
            throw new RuntimeException("[CookieParser] invalid cookie value: " + rawCookie);
        }

        String[] cookieValues = tokens[0].split("=");
        if (cookieValues.length != 2) {
            throw new RuntimeException("[CookieParser] invalid cookie value: " + rawCookie);
        }
        String cookieName = cookieValues[0];
        String cookieValue = cookieValues[1];

        Map<String, String> cookieFields = new HashMap<>();
        for (int i = 1; tokens.length > i; i++) {
            String[] keyValue = tokens[i].split("=");
            System.out.println(Arrays.toString(keyValue));
            if (keyValue.length == 1) {
                cookieFields.put(keyValue[0], "");
            } else if (keyValue.length == 2) {
                cookieFields.put(keyValue[0], keyValue[1]);
            } else {
                throw new RuntimeException("[CookieParser] invalid cookie value: " + rawCookie);
            }
        }

        return Cookie.of(cookieName, cookieValue, cookieFields);
    }
}
