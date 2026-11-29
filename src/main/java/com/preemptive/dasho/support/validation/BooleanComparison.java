package com.preemptive.dasho.support.validation;

public final class BooleanComparison {
    public static int compare(boolean param0, boolean param1) {
        return param0 == param1 ? 0 : (param0 ? 1 : -1);
    }
}
