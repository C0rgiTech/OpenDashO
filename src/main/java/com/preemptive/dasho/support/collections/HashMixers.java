package com.preemptive.dasho.support.collections;

import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class HashMixers {
    public static int mix32(int param0) {
        return (int)(461845907L * (long)Integer.rotateLeft((int)((long)param0 * -862048943L), 15));
    }

    public static int hash(@NullableDecl Object param0) {
        int n;
        if (param0 == null) {
            n = 0;
            return HashMixers.mix32(n);
        }
        n = param0.hashCode();
        return HashMixers.mix32(n);
    }

    public static int capacity(int param0, double param1) {
        int v3;
        if ((param0 = Math.max(param0, 2)) > (int)(param1 * (double)(v3 = Integer.highestOneBit(param0)))) {
        } else {
            return v3;
        }
        return (v3 <<= 1) > 0 ? v3 : 0x40000000;
    }
}
