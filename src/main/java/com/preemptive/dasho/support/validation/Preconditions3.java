package com.preemptive.dasho.support.validation;

public class Preconditions3 {
    public static void checkState(boolean param0, String param1) {
        if (!param0) {
            throw new IllegalStateException(param1);
        }
    }

    public static void checkState(boolean param0, String param1, Object param2) {
        if (!param0) {
            throw new IllegalStateException(String.format(param1, param2));
        }
    }

    public static void checkNotNull(Object param0, String param1) {
        if (param0 == null) {
            throw new IllegalStateException(param1 + " is null");
        }
    }
}
