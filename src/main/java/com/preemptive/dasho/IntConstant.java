package com.preemptive.dasho;

import com.preemptive.dasho.AbstractTextElement;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.IntCodeKey;

public class IntConstant
extends AbstractTextElement
implements EncodedValue {
    public final int value;

    public IntConstant(int param1) {
        this.value = param1;
    }

    public static IntConstant valueOf(IntCodeKey param0) {
        if (param0 instanceof IntConstant) {
            return (IntConstant)param0;
        }
        return new IntConstant(param0.getIntCode());
    }

    @Override
    public int getIntCode() {
        return this.value;
    }
}

