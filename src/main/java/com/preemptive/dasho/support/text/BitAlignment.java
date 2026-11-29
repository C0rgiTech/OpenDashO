package com.preemptive.dasho.support.text;

public abstract class BitAlignment {
    public static int alignUp(int param0, int param1) {
        int v2 = param1 - 1;
        assert (param1 >= 0 && (v2 & param1) == 0);
        return param0 + v2 & ~v2;
    }
}
