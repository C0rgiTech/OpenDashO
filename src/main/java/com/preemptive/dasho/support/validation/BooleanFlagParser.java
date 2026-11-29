package com.preemptive.dasho.support.validation;

public final class BooleanFlagParser {
    public static boolean isEnabled(String param0) {
        if (param0 == null) {
            return false;
        }
        return (param0 = param0.trim()).equalsIgnoreCase("on") || Boolean.valueOf(param0) != false;
    }
}
