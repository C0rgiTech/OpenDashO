package com.preemptive.dasho.support.collections;

public class SaturatingArithmetic {
    public static int addSaturatingAtMost(int param0, int param1, int param2) {
        int n;
        try {
            int v3 = Math.addExact(param0, param1);
            n = Math.min(v3, param2);
        }
        catch (ArithmeticException arithmeticException) {
            return param2;
        }
        return n;
    }
}
