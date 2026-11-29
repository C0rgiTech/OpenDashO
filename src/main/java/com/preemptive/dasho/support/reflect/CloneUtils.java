package com.preemptive.dasho.support.reflect;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class CloneUtils {
    public static <T> T clone(T param0) throws CloneNotSupportedException {
        Method v2;
        if (param0 == null) {
            return null;
        }
        if (!(param0 instanceof Cloneable)) throw new CloneNotSupportedException();
        Class<?> v1 = param0.getClass();
        try {
            v2 = v1.getMethod("clone", null);
        }
        catch (NoSuchMethodException v3) {
            throw new NoSuchMethodError(v3.getMessage());
        }
        try {
            var v3 = v2.invoke(param0, null);
            return (T)v3;
        }
        catch (IllegalAccessException v3) {
            throw new IllegalAccessError(v3.getMessage());
        }
        catch (InvocationTargetException v3) {
            Throwable v4 = v3.getCause();
            if (!(v4 instanceof CloneNotSupportedException)) throw new Error("Unexpected exception", v4);
            throw (CloneNotSupportedException)v4;
        }
    }
}
