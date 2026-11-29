package com.preemptive.dasho.app;

public class ArgumentCheck {
    public static void checkArgument(boolean param0, String param1, Object ... param2) {
        if (!param0) {
            throw new IllegalArgumentException(String.format(param1, param2));
        }
    }
}
