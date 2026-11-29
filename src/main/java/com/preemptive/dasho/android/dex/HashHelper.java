package com.preemptive.dasho.android.dex;

public final class HashHelper {
    public static int hashLong(long param0) {
        if (param0 > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        if (param0 < Integer.MIN_VALUE) {
            return Integer.MIN_VALUE;
        }
        return (int)param0;
    }

    public static int compareInts(int param0, int param1) {
        if (param0 < param1) {
            return -1;
        }
        if (param0 <= param1) return 0;
        return 1;
    }

    public static int packBytes(byte param0, byte param1, byte param2, byte param3) {
        return param0 << 24 | (param1 & 0xFF) << 16 | (param2 & 0xFF) << 8 | param3 & 0xFF;
    }
}
