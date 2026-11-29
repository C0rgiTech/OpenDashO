package com.preemptive.dasho;

import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.LongCodeKey;
import com.preemptive.dasho.LongComparator;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractLongElement
implements LongCodeKey {
    @Override
    public int hashCode() {
        long v1 = this.getLongCode();
        int v3 = (int)v1;
        return v3 * 31 + (int)(v1 >>> 32);
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof LongCodeKey)) return false;
        if (this.getLongCode() != ((LongCodeKey)param1).getLongCode()) return false;
        return true;
    }

    @Override
    public int compareToKey(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return LongComparator.compare(this.getLongCode(), ((LongCodeKey)param1).getLongCode());
    }

    @Override
    public int getTypeId() {
        return 6;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

