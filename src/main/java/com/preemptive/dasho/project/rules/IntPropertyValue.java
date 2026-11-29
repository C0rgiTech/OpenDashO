package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.logging.CounterBase;

public class IntPropertyValue
implements CounterBase {
    private int intValue = 0;

    public IntPropertyValue(int param1) {
        this.intValue = param1;
    }
}
