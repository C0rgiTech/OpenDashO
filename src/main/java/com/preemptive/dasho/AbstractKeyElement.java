package com.preemptive.dasho;

import com.preemptive.dasho.CharCodeKey;
import com.preemptive.dasho.CharComparison;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractKeyElement
implements CharCodeKey {
    @Override
    public int hashCode() {
        return this.getCharCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof CharCodeKey)) return false;
        if (this.getCharCode() != ((CharCodeKey)param1).getCharCode()) return false;
        return true;
    }

    @Override
    public int compareToKey(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return CharComparison.compare(this.getCharCode(), ((CharCodeKey)param1).getCharCode());
    }

    @Override
    public int getTypeId() {
        return 3;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

