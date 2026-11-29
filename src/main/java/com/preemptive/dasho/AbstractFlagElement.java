package com.preemptive.dasho;

import com.preemptive.dasho.ByteCodeKey;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractFlagElement
implements ByteCodeKey {
    @Override
    public int hashCode() {
        return this.getByteCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 instanceof ByteCodeKey) {
            return this.getByteCode() == ((ByteCodeKey)param1).getByteCode();
        }
        return false;
    }

    @Override
    public int compareToKey(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return HashHelper.compareInts(this.getByteCode(), ((ByteCodeKey)param1).getByteCode());
    }

    @Override
    public int getTypeId() {
        return 0;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

