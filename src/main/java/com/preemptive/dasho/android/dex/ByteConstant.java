package com.preemptive.dasho.android.dex;
import com.preemptive.dasho.support.collections.PriorityValue;


import com.preemptive.dasho.support.validation.AbstractFlagElement;

public class ByteConstant
extends AbstractFlagElement
implements EncodedValue {
    public final byte value;

    public ByteConstant(byte param1) {
        this.value = param1;
    }

    public static ByteConstant valueOf(ByteCodeKey param0) {
        if (param0 instanceof ByteConstant) {
            return (ByteConstant)param0;
        }
        return new ByteConstant(param0.getByteCode());
    }

    @Override
    public byte getByteCode() {
        return this.value;
    }
    @Override
    public int compareTo(PriorityValue param1) {
        return this.compareToKey(param1);
    }

}
