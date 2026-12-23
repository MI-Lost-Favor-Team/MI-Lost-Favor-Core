package dev.wp.milfcore.common.compat.embers;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ReflectionMemo {
    private static final class Absent extends NoSuchMethodException {
        Absent(String name) {
            super(name);
        }

        @Override
        public synchronized Throwable fillInStackTrace() {
            return this;
        }
    }

    private static final ClassValue<Map<String, Object>> METHODS = new ClassValue<>() {
        @Override
        protected Map<String, Object> computeValue(Class<?> type) {
            return new ConcurrentHashMap<>();
        }
    };

    private ReflectionMemo() {
    }

    public static Method getMethod(Class<?> type, String name, Class<?>[] parameters) throws NoSuchMethodException {
        Map<String, Object> methods = METHODS.get(type);
        Object cached = methods.get(name);
        if (cached == null) {
            try {
                cached = type.getMethod(name, parameters);
            } catch (NoSuchMethodException e) {
                cached = new Absent(name);
            }
            methods.put(name, cached);
        }
        if (cached instanceof Absent absent) throw absent;
        return (Method) cached;
    }
}
