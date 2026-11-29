package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.app.ArgumentCheck;
import java.util.Random;

public class RangeRandomizer {
    private static final Random random = new Random();

    public static int nextInt(int param0, int param1) {
        ArgumentCheck.checkArgument(param1 >= param0, "Start value must be smaller or equal to end value.", new Object[0]);
        ArgumentCheck.checkArgument(param0 >= 0, "Both range values must be non-negative.", new Object[0]);
        if (param0 == param1) {
            return param0;
        }
        return param0 + random.nextInt(param1 - param0);
    }
}
