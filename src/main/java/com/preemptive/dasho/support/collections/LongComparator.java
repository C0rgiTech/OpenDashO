package com.preemptive.dasho.support.collections;

public final class LongComparator {
    public static int compare(long param0, long param2) {
        if (param0 < param2) {
            return -1;
        }
        if (param0 <= param2) return 0;
        return 1;
    }
}
