package webserver.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.core.handler.DynamicHandler;
import webserver.core.handler.Handler;
import webserver.core.mapper.HandlerMapper;
import webserver.util.ReflectionUtil;

import java.io.File;
import java.io.IOException;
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

    public static void initContainer(List<Class<?>> configClasses) throws InvocationTargetException, IllegalAccessException, IOException, ClassNotFoundException, InstantiationException {
        registerObjectFromConfigs(configClasses);
        registerHandlersFromPackage(DEFAULT_HANDLER_PACKAGE_NAME);
        HandlerMapper handlerMapper = getObjectFromContainer(HandlerMapper.class);
        handlerMapper.initMappingTable(handlers);
    }

    public static <T> T getObjectFromContainer(Class<T> clazz) {
        T object = clazz.cast(container.get(clazz));
        if (object == null) {
            throw new RuntimeException("[ApplicationContext] failed to get " + clazz.getName() + " object.");
        }
        return object;
    }

    private static void registerObjectFromConfigs(List<Class<?>> configClasses) throws InvocationTargetException, IllegalAccessException {
        for (Class<?> configClass : configClasses) {
            for (Method method : configClass.getDeclaredMethods()) {
                Class<?> returnType = method.getReturnType();
                Object object = container.getOrDefault(returnType, getObjectFromConfig(configClass, returnType));
                container.put(returnType, object);
            }
        }
    }

    private static <T> T getObjectFromConfig(Class<?> configClass, Class<T> clazz) throws InvocationTargetException, IllegalAccessException {
        for (Method method : configClass.getDeclaredMethods()) {
            if (method.getReturnType().equals(clazz)) {
                Object[] arguments = Arrays.stream(method.getParameterTypes()).map(parameterClass ->
                {
                    try {
                        Object argument = container.get(parameterClass);
                        if (argument == null) {
                            argument = getObjectFromConfig(configClass, parameterClass);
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

    private static void registerHandlersFromPackage(String handlerPackageName) throws IOException, ClassNotFoundException, InvocationTargetException, InstantiationException, IllegalAccessException {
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
                        DynamicHandler<?> dynamicHandler = (DynamicHandler<?>) container.getOrDefault(
                                clazz, ReflectionUtil.createInstance(clazz));
                        handlers.add(dynamicHandler);
                        logger.debug("[ApplicationContext] handler registered: {}", clazz.getName());
                    }
                }
            }
        }
    }
}
