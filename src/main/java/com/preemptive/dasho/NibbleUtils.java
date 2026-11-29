package com.preemptive.dasho;

public abstract class NibbleUtils {
    public static int highNibbleSigned(int param0) {
        return param0 << 24 >> 28;
    }

    public static int highNibble(int param0) {
        return (param0 & 0xF0) >>> 4;
    }

    public static int lowNibble(int param0) {
        return param0 & 0xF;
    }
}

