package com.preemptive.dasho.support.json;

import java.lang.reflect.Type;

public final class Primitives {
    public static boolean isPrimitive(Type param0) {
        return param0 instanceof Class && ((Class)param0).isPrimitive();
    }

    public static <T> Class<T> wrap(Class<T> param0) {
        if (param0 == Integer.TYPE) {
            return (Class<T>)Integer.class;
        }
        if (param0 == Float.TYPE) {
            return (Class<T>)Float.class;
        }
        if (param0 == Byte.TYPE) {
            return (Class<T>)Byte.class;
        }
        if (param0 == Double.TYPE) {
            return (Class<T>)Double.class;
        }
        if (param0 == Long.TYPE) {
            return (Class<T>)Long.class;
        }
        if (param0 == Character.TYPE) {
            return (Class<T>)Character.class;
        }
        if (param0 == Boolean.TYPE) {
            return (Class<T>)Boolean.class;
        }
        if (param0 == Short.TYPE) {
            return (Class<T>)Short.class;
        }
        if (param0 != Void.TYPE) {
            return param0;
        }
        return (Class<T>)Void.class;
    }
}
