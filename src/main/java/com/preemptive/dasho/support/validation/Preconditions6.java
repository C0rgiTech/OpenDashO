package com.preemptive.dasho.support.validation;

public final class Preconditions6 {
    public static <T> T checkNotNull(T param0) {
        if (param0 == null) {
            throw new NullPointerException();
        }
        return param0;
    }

    public static void checkArgument(boolean param0) {
        if (!param0) {
            throw new IllegalArgumentException();
        }
    }
}
