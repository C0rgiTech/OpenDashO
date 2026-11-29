package com.preemptive.dasho.android.dex;
import com.preemptive.dasho.support.collections.PriorityValue;


import com.preemptive.dasho.support.collections.AbstractEquivalence;

public class BooleanValue2
extends AbstractEquivalence
implements EncodedValue {
    public static final BooleanValue2 TRUE = new BooleanValue2(true);
    public static final BooleanValue2 FALSE = new BooleanValue2(false);
    public final boolean value;

    private BooleanValue2(boolean param1) {
        this.value = param1;
    }

    public static BooleanValue2 createutx(boolean param0) {
        BooleanValue2 booleanValue2;
        if (param0) {
            booleanValue2 = TRUE;
            return booleanValue2;
        }
        booleanValue2 = FALSE;
        return booleanValue2;
    }

    public static BooleanValue2 fromType(BooleanValue param0) {
        return BooleanValue2.createutx(param0.getBoolean());
    }

    @Override
    public boolean getBoolean() {
        return this.value;
    }

    @Override
    public int compareTo(PriorityValue param1) {
        boolean v2 = param1 instanceof BooleanValue2 ? ((BooleanValue2)param1).value : false;
        return Boolean.compare(this.value, v2);
    }
}
