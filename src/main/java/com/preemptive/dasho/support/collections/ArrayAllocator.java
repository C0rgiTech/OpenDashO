package com.preemptive.dasho.support.collections;

import java.lang.reflect.Array;
import java.util.Arrays;

public final class ArrayAllocator {
    public static <T> T[] newArray(T[] param0, int param1) {
        Class<?> v2 = param0.getClass().getComponentType();
        return (T[])Array.newInstance(v2, param1);
    }

    public static <T> T[] copyOfRange(Object[] param0, int param1, int param2, T[] param3) {
        return (T[])Arrays.copyOfRange(param0, param1, param2, param3.getClass());
    }
}
