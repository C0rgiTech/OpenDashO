package com.preemptive.dasho;

import com.preemptive.dasho.FieldRefValue;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractRefElement
implements FieldRefValue {
    @Override
    public int hashCode() {
        return this.getFieldReference().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 instanceof FieldRefValue) {
            return this.getFieldReference().equals(((FieldRefValue)param1).getFieldReference());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return this.getFieldReference().compareTo(((FieldRefValue)param1).getFieldReference());
    }

    @Override
    public int getTypeId() {
        return 25;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

