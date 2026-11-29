package com.preemptive.dasho.support.collections;

public class SignificanceRounder {
    public static double roundToSignificance(double param0, int param2) {
        if (param0 > 100.0 || param0 < 0.0) {
            throw new IllegalArgumentException("The significance must be between 0 and 100");
        }
        return param0 + 1.0 / (double)(1L << param2 + 3);
    }
}
