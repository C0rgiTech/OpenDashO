package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;

public abstract class AbstractChoiceElement
implements MethodHandleValue {
    @Override
    public int hashCode() {
        return this.getMethodHandle().hashCode();
    }

    @Override
    public boolean equals(Object param1) {
        if (param1 instanceof MethodHandleValue) {
            return this.getMethodHandle().equals(((MethodHandleValue)param1).getMethodHandle());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return this.getMethodHandle().compareTo(((MethodHandleValue)param1).getMethodHandle());
    }

    @Override
    public int getTypeId() {
        return 22;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
