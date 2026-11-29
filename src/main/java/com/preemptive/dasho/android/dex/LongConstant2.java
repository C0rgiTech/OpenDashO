package com.preemptive.dasho.android.dex;
import com.preemptive.dasho.support.collections.PriorityValue;


import com.preemptive.dasho.support.collections.AbstractLongElement;

public class LongConstant2
extends AbstractLongElement
implements EncodedValue {
    public final long value;

    public LongConstant2(long param1) {
        this.value = param1;
    }

    public static LongConstant2 valueOf(LongCodeKey param0) {
        if (param0 instanceof LongConstant2) {
            return (LongConstant2)param0;
        }
        return new LongConstant2(param0.getLongCode());
    }

    @Override
    public long getLongCode() {
        return this.value;
    }

    @Override
    public int compareTo(PriorityValue param1) {
        long v2 = param1 instanceof LongConstant2 ? ((LongConstant2)param1).value : Long.MIN_VALUE;
        return Long.compare(this.value, v2);
    }
}
