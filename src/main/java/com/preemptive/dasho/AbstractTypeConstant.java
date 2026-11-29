package com.preemptive.dasho;

import com.preemptive.dasho.ComparableAnnotation;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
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

