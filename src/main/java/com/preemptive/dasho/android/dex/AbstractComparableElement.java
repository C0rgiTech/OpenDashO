package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import com.preemptive.dasho.support.text.StringValue;
import javax.annotation.Nullable;

public abstract class AbstractComparableElement
implements StringValue {
    @Override
    public int hashCode() {
        return this.getString().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 instanceof StringValue) {
            return this.getString().equals(((StringValue)param1).getString());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return this.getString().compareTo(((StringValue)param1).getString());
    }

    @Override
    public int getTypeId() {
        return 24;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
