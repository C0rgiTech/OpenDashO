package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.FieldRefHolder;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public abstract class AbstractCollectionElement
implements FieldRefHolder {
    @Override
    public int hashCode() {
        return this.getFieldReference().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 instanceof FieldRefHolder) {
            return this.getFieldReference().equals(((FieldRefHolder)param1).getFieldReference());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return this.getFieldReference().compareTo(((FieldRefHolder)param1).getFieldReference());
    }

    @Override
    public int getTypeId() {
        return 27;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
