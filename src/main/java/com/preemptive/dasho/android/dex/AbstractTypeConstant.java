package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public abstract class AbstractTypeConstant
implements ComparableAnnotation {
    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        return param1 instanceof ComparableAnnotation;
    }

    @Override
    public int comparePriority(@NonNull PriorityValue param1) {
        return HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
    }

    @Override
    public int getTypeId() {
        return 30;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
