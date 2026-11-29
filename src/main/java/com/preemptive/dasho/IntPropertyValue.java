package com.preemptive.dasho;

import com.preemptive.dasho.CounterBase;

public class IntPropertyValue
implements CounterBase {
    private int intValue = 0;

    public IntPropertyValue(int param1) {
        this.intValue = param1;
    }
}

