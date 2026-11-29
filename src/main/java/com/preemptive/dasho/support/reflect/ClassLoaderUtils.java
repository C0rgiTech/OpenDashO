package com.preemptive.dasho.support.reflect;

import java.net.URL;

public class ClassLoaderUtils {
    public static URL getResource(String param0) {
        ClassLoader v1 = Thread.currentThread().getContextClassLoader();
        return v1 == null ? ClassLoader.getSystemResource(param0) : v1.getResource(param0);
    }

    public static Class loadClass(String param0) throws ClassNotFoundException {
        Class<?> clazz;
        ClassLoader v1 = Thread.currentThread().getContextClassLoader();
        if (v1 == null) {
            clazz = Class.forName(param0);
            return clazz;
        }
        clazz = v1.loadClass(param0);
        return clazz;
    }

    public static Class loadRelatedClass(Class param0, String param1) throws ClassNotFoundException {
        if (param0 != null && param0.getClassLoader() != null) {
            return param0.getClassLoader().loadClass(param1);
        }
        return ClassLoaderUtils.loadClass(param1);
    }
}
