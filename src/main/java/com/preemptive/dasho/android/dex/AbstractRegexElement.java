package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;

public abstract class AbstractRegexElement
implements PrototypeValue {
    @Override
    public int hashCode() {
        return this.getPrototype().hashCode();
    }

    @Override
    public boolean equals(Object param1) {
        if (param1 instanceof PrototypeValue) {
            return this.getPrototype().equals(((PrototypeValue)param1).getPrototype());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return this.getPrototype().compareTo(((PrototypeValue)param1).getPrototype());
    }

    @Override
    public int getTypeId() {
        return 21;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
