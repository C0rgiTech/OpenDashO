package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.android.dex.HashHelper;
import com.preemptive.dasho.bytecode.model.MethodRefValue;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import com.preemptive.dasho.android.dex.SmaliTypeFormatter;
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
