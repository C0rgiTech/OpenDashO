package com.preemptive.dasho;

import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.IterableComparisonUtils;
import com.preemptive.dasho.ListValue;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractObjectElement
implements ListValue {
    @Override
    public int hashCode() {
        return this.getEntries().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 instanceof ListValue) {
            return this.getEntries().equals(((ListValue)param1).getEntries());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return IterableComparisonUtils.compareCollections(this.getEntries(), ((ListValue)param1).getEntries());
    }

    @Override
    public int getTypeId() {
        return 28;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

