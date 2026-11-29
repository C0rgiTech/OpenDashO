package com.preemptive.dasho;

import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.MethodRefValue;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractNamedElement2
implements MethodRefValue {
    @Override
    public int hashCode() {
        return this.getMethodReference().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 instanceof MethodRefValue) {
            return this.getMethodReference().equals(((MethodRefValue)param1).getMethodReference());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return this.getMethodReference().compareTo(((MethodRefValue)param1).getMethodReference());
    }

    @Override
    public int getTypeId() {
        return 26;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

