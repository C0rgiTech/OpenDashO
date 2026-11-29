package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public abstract class AbstractKeyHasher
implements FloatCodeKey {
    @Override
    public int hashCode() {
        return Float.floatToRawIntBits(this.getFloatCode());
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 == null) return false;
        if (!(param1 instanceof FloatCodeKey)) return false;
        if (Float.floatToRawIntBits(this.getFloatCode()) != Float.floatToRawIntBits(((FloatCodeKey)param1).getFloatCode())) return false;
        return true;
    }

    @Override
    public int compareToKey(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return Float.compare(this.getFloatCode(), ((FloatCodeKey)param1).getFloatCode());
    }

    @Override
    public int getTypeId() {
        return 16;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}
