package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.validation.BooleanComparison;
import com.preemptive.dasho.android.dex.BooleanValue;
import com.preemptive.dasho.android.dex.HashHelper;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractEquivalence
implements BooleanValue {
    @Override
    public int hashCode() {
        if (!this.getBoolean()) return 0;
        return 1;
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof BooleanValue)) return false;
        if (this.getBoolean() != ((BooleanValue)param1).getBoolean()) return false;
        return true;
    }

    @Override
    public int hashElement(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return BooleanComparison.compare(this.getBoolean(), ((BooleanValue)param1).getBoolean());
    }

    @Override
    public int getTypeId() {
        return 31;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
