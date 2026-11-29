package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.android.dex.HashHelper;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.SmaliTypeFormatter;
import com.preemptive.dasho.support.text.TextValue;
import javax.annotation.Nullable;

public abstract class AbstractValueElement
implements TextValue {
    @Override
    public int hashCode() {
        return this.getString().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 instanceof TextValue) {
            return this.getString().equals(((TextValue)param1).getString());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return this.getString().compareTo(((TextValue)param1).getString());
    }

    @Override
    public int getTypeId() {
        return 23;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
