package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIntElement;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.ShortCodeKey;

public class ShortConstant
extends AbstractIntElement
implements EncodedValue {
    public final short value;

    public ShortConstant(short param1) {
        this.value = param1;
    }

    public static ShortConstant valueOf(ShortCodeKey param0) {
        if (param0 instanceof ShortConstant) {
            return (ShortConstant)param0;
        }
        return new ShortConstant(param0.getShortCode());
    }

    @Override
    public short getShortCode() {
        return this.value;
    }
    @Override
    public int compareTo(PriorityValue param1) {
        return this.compareToKey(param1);
    }

}

