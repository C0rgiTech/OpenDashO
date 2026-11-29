package com.preemptive.dasho;

import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.IntCodeKey;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractTextElement
implements IntCodeKey {
    @Override
    public int hashCode() {
        return this.getIntCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof IntCodeKey)) return false;
        if (this.getIntCode() != ((IntCodeKey)param1).getIntCode()) return false;
        return true;
    }

    @Override
    public int compareToKey(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return HashHelper.compareInts(this.getIntCode(), ((IntCodeKey)param1).getIntCode());
    }

    @Override
    public int getTypeId() {
        return 4;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }

    @Override
    public int compareTo(PriorityValue param1) {
        return this.compareToKey(param1);
    }
}
