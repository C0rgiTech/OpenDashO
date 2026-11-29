package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.android.dex.DoubleValue;
import com.preemptive.dasho.android.dex.HashHelper;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractHashFunction
implements DoubleValue {
    @Override
    public int hashCode() {
        long v1;
        long l = v1 = Double.doubleToRawLongBits(this.getDouble());
        return (int)(l ^ l >>> 32);
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof DoubleValue)) return false;
        if (Double.doubleToRawLongBits(this.getDouble()) != Double.doubleToRawLongBits(((DoubleValue)param1).getDouble())) return false;
        return true;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return Double.compare(this.getDouble(), ((DoubleValue)param1).getDouble());
    }

    @Override
    public int getTypeId() {
        return 17;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
