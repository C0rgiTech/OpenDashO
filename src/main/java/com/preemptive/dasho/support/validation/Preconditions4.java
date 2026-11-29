package com.preemptive.dasho.support.validation;

import com.preemptive.dasho.support.collections.ArrayAllocator;

public final class Preconditions4 {
    public static <T> T[] checkElementsNotNull(T[] param0, int param1) {
        return ArrayAllocator.newArray(param0, param1);
    }

    public static Object[] checkVarargs(Object ... param0) {
        return Preconditions4.checkElements(param0, param0.length);
    }

    public static Object[] checkElements(Object[] param0, int param1) {
        int v2 = 0;
        while (v2 < param1) {
            Preconditions4.checkNotNull(param0[v2], v2);
            ++v2;
        }
        return param0;
    }

    public static Object checkNotNull(Object param0, int param1) {
        if (param0 == null) {
            throw new NullPointerException("at index " + param1);
        }
        return param0;
    }
}
