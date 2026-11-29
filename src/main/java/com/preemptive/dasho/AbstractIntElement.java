package com.preemptive.dasho;

import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.ShortCodeKey;
import com.preemptive.dasho.ShortComparison;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class AbstractIntElement
implements ShortCodeKey {
    @Override
    public int hashCode() {
        return this.getShortCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof ShortCodeKey)) return false;
        if (this.getShortCode() != ((ShortCodeKey)param1).getShortCode()) return false;
        return true;
    }

    @Override
    public int compareToKey(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return ShortComparison.compare(this.getShortCode(), ((ShortCodeKey)param1).getShortCode());
    }

    @Override
    public int getTypeId() {
        return 2;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

