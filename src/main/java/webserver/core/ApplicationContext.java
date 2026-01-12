package webserver.core;

import config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static webserver.constant.WebServerConstant.DEFAULT_HANDLER_PACKAGE_NAME;

public class ApplicationContext {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationContext.class);

    private static final Map<Class<?>, Object> container = new HashMap<>();
    private static final List<DynamicHandler<?>> handlers = new ArrayList<>();

    public static <T> T getObject(Class<T> clazz) {
        T object = clazz.cast(container.get(clazz));
        if (object == null) {
            throw new RuntimeException("[ApplicationContext] failed to get " + clazz.getName() + " object.");
        }
        return object;
    }

    // TODO : AppConfig 에 직접적으로 의존하고 있는데, Config 도 자동으로 찾아서 가져오도록 만들기
    public static void initContainer() throws InvocationTargetException, IllegalAccessException, IOException, ClassNotFoundException, NoSuchMethodException, InstantiationException {
        // java reflection 으로 AppConfig.java 의 모든 메서드 호출
        for (Method method : AppConfig.class.getDeclaredMethods()) {
            Class<?> returnType = method.getReturnType();
            Object object = getObjectFromConfig(returnType);
            container.put(returnType, object);
            if (object instanceof DynamicHandler) {
                handlers.add((DynamicHandler<?>) object);
            }
        }
        getHandlers(DEFAULT_HANDLER_PACKAGE_NAME);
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

    private static void getHandlers(String handlerPackageName) throws IOException, ClassNotFoundException, InvocationTargetException, InstantiationException, IllegalAccessException {
        logger.info("[ApplicationContext] Start to scan handlers from package: " + handlerPackageName);
        // @Handler 어노테이션이 붙은 클래스의 인스턴스를 생성하여 컨테이너에 저장 (컨테이너에 없다면)
        String packagePath = handlerPackageName.replace('.', '/');
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        Enumeration<URL> handlerClassFileUrls = classLoader.getResources(packagePath);
        while (handlerClassFileUrls.hasMoreElements()) {
            URL resource = handlerClassFileUrls.nextElement();
            File handlerPackage = new File(resource.getFile());
            if (!handlerPackage.isDirectory()) {
                throw new IllegalArgumentException("[ApplicationContext] Invalid handler package: " + handlerPackageName);
            }
            for (File handlerClassFile : handlerPackage.listFiles()) {
                if (handlerClassFile.getName().endsWith(".class")) {
                    String className = handlerPackageName + "." + handlerClassFile.getName().replace(".class", "");
                    Class<?> clazz = Class.forName(className);
                    if (clazz.isAnnotationPresent(Handler.class)) {
                        logger.debug("[ApplicationContext] handler registered: {}", clazz.getName());
                        DynamicHandler<?> dynamicHandler = (DynamicHandler<?>) container.getOrDefault(
                                clazz, createInstance(clazz));
                        handlers.add(dynamicHandler);
                    }
                }
            }
        }
    }

    private static Object createInstance(Class<?> clazz) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        Constructor<?>[] constructors = clazz.getConstructors();
        if (constructors.length == 0) {
            throw new IllegalArgumentException("[ApplicationContext] no-argument constructor found for " + clazz.getName());
        }
        Constructor<?> constructor = constructors[0];
        Object[] arguments = Arrays.stream(constructor.getParameterTypes()).map(ApplicationContext::getObject).toArray();

        return constructor.newInstance(arguments);
    }
}
