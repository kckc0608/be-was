package webserver.core;

import config.AppConfig;
import webserver.core.handler.DynamicHandler;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApplicationContext {

    private static Map<Class<?>, Object> container = new HashMap<>();
    private static List<DynamicHandler> handlers = new ArrayList<>();

    public static <T> T getObject(Class<T> clazz) {
        T object = clazz.cast(container.get(clazz));
        if (object == null) {
            throw new RuntimeException("[ApplicationContext] failed to get " + clazz.getName() + " object.");
        }
        return object;
    }

    // TODO : AppConfig 에 직접적으로 의존하고 있는데, Config 도 자동으로 찾아서 가져오도록 만들기
    public static void initContainer() throws InvocationTargetException, IllegalAccessException {
        // java reflection 으로 AppConfig.java 의 모든 메서드 호출
        for (Method method : AppConfig.class.getDeclaredMethods()) {
            Class<?> returnType = method.getReturnType();
            Object object = getObjectFromConfig(returnType);
            container.put(returnType, object);
            if (object instanceof DynamicHandler) {
                handlers.add((DynamicHandler) object);
            }
        }
        HandlerMapper handlerMapper = getObject(HandlerMapper.class);
        handlerMapper.initMappingTable(handlers);
    }

    private static <T> T getObjectFromConfig(Class<T> clazz) throws InvocationTargetException, IllegalAccessException {
        for (Method method : AppConfig.class.getDeclaredMethods()) {
            if (method.getReturnType().equals(clazz)) {
                Object[] arguments = Arrays.stream(method.getParameterTypes()).map(parameterClass ->
                {
                    try {
                        Object argument = container.get(parameterClass);
                        if (argument == null) {
                            argument = getObjectFromConfig(parameterClass);
                            container.put(parameterClass, argument);
                        }
                        return argument;
                    } catch (InvocationTargetException | IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }).toArray();
                return clazz.cast(method.invoke(null, arguments));
            }
        }
        throw new IllegalAccessException("[ApplicationContext] failed to get " + clazz.getName() + " object.");
    }
}
