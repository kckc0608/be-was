package webserver.util;

import webserver.core.ApplicationContext;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

public class ReflectionUtil {

    private ReflectionUtil() {}

    public static Object createInstance(Class<?> clazz) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        Constructor<?>[] constructors = clazz.getConstructors();
        if (constructors.length == 0) {
            throw new IllegalArgumentException("[ReflectionUtil] no-argument constructor found for " + clazz.getName());
        }
        if (constructors.length != 1) {
            throw new IllegalArgumentException("[ReflectionUtil] because of multiple constructor, cannot choose for " + clazz.getName());
        }
        Constructor<?> constructor = constructors[0];
        Object[] arguments = Arrays.stream(constructor.getParameterTypes())
                .map(ApplicationContext::getObjectFromContainer)
                .toArray();

        return constructor.newInstance(arguments);
    }
}
