package com.preemptive.dasho;

import com.preemptive.dasho.FloatCodeKey;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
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

