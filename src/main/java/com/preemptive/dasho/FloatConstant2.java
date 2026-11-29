package com.preemptive.dasho;

import com.preemptive.dasho.AbstractKeyHasher;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.FloatCodeKey;

public class FloatConstant2
extends AbstractKeyHasher
implements EncodedValue {
    public final float value;

    public FloatConstant2(float param1) {
        this.value = param1;
    }

    public static FloatConstant2 valueOf(FloatCodeKey param0) {
        if (param0 instanceof FloatConstant2) {
            return (FloatConstant2)param0;
        }
        return new FloatConstant2(param0.getFloatCode());
    }

    @Override
    public float getFloatCode() {
        return this.value;
    }

    @Override
    public int compareTo(PriorityValue param1) {
        float v2 = param1 instanceof FloatConstant2 ? ((FloatConstant2)param1).value : Float.NaN;
        return Float.compare(this.value, v2);
    }
}

