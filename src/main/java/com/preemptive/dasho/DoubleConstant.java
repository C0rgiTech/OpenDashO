package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHashFunction;
import com.preemptive.dasho.DoubleValue;
import com.preemptive.dasho.EncodedValue;

public class DoubleConstant
extends AbstractHashFunction
implements EncodedValue {
    public final double value;

    public DoubleConstant(double param1) {
        this.value = param1;
    }

    public static DoubleConstant valueOf(DoubleValue param0) {
        if (param0 instanceof DoubleConstant) {
            return (DoubleConstant)param0;
        }
        return new DoubleConstant(param0.getDouble());
    }

    @Override
    public double getDouble() {
        return this.value;
    }
}

