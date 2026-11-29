package com.preemptive.dasho.support.io;

public final class ByteArrayFiller {
    public static void fill(byte[] param0, byte param1) {
        for (int v2 = 0; v2 < param0.length; ++v2) {
            param0[v2] = param1;
        }
    }
}
