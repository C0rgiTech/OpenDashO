package com.preemptive.dasho.support.collections;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ArrayUtils
implements Cloneable,
Serializable {
    public static <T> T[] append(T[] param0, Object param1) {
        if (param1 == null) return param0;
        if (param0 == null) {
            return param0;
        }
        int v2 = param0.length;
        do {
            int n = v2;
            if (n <= 0) return param0;
        } while (!param1.equals(param0[v2 += -1]));
        Class<?> v3 = param0 == null ? param1.getClass() : param0.getClass().getComponentType();
        T[] v4 = (T[])Array.newInstance(v3, Array.getLength(param0) - 1);
        if (v2 > 0) {
            System.arraycopy(param0, 0, v4, 0, v2);
        }
        if (v2 + 1 >= param0.length) return v4;
        System.arraycopy(param0, v2 + 1, v4, v2, param0.length - (v2 + 1));
        return v4;
    }

    public static <T> T[] appendTyped(T[] param0, T param1, Class<?> param2) {
        if (param0 == null) {
            if (param2 == null && param1 != null) {
                param2 = param1.getClass();
            }
        } else {
            T[] v3 = Arrays.copyOf(param0, param0.length + 1);
            v3[param0.length] = param1;
            return v3;
        }
        T[] v3 = (T[])Array.newInstance(param2, 1);
        v3[0] = param1;
        return v3;
    }

    public static <E> List<E> asList(E[] param0) {
        if (param0 == null || param0.length == 0) {
            return new ArrayList();
        }
        return new ArrayList<E>(Arrays.asList(param0));
    }
}
