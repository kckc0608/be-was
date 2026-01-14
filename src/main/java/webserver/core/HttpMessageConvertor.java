package webserver.core;

import java.lang.reflect.Type;

public class HttpMessageConvertor<T> {

    public T convert(byte[] rawBody, Type bodyType) {
        if (bodyType.equals(String.class)) {
            return (T) new String(rawBody);
        }
        if (bodyType.equals(byte[].class)) {
            return (T) rawBody;
        }
        if (bodyType.equals(Void.class)) {
            return null;
        }
        throw new RuntimeException("[HttpMessageConvertor] unsupported body type: " + bodyType);
    }


}
