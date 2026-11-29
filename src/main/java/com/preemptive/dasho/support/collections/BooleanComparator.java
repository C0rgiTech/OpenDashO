package com.preemptive.dasho.support.collections;

public class BooleanComparator {
    public static int compare(boolean param0, boolean param1) {
        if (param0 == param1) {
            return 0;
        }
        if (!param0) return -1;
        return 1;
    }
}
