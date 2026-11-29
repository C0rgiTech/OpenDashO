package com.preemptive.dasho;

import com.preemptive.dasho.ClassTypeInfo2;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.IterableComparisonUtils;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractKeyComparator
implements ClassTypeInfo2 {
    @Override
    public int hashCode() {
        int v1 = this.getName().hashCode();
        return v1 * 31 + this.getMemberSet().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof ClassTypeInfo2)) return false;
        ClassTypeInfo2 v2 = (ClassTypeInfo2)param1;
        if (!this.getName().equals(v2.getName())) return false;
        if (!this.getMemberSet().equals(v2.getMemberSet())) return false;
        return true;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        ClassTypeInfo2 v3 = (ClassTypeInfo2)param1;
        v2 = this.getName().compareTo(v3.getName());
        if (v2 == 0) {
            return IterableComparisonUtils.compareSortedCollections(this.getMemberSet(), v3.getMemberSet());
        }
        return v2;
    }

    @Override
    public int getTypeId() {
        return 29;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

