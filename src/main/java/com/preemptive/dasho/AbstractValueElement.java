package com.preemptive.dasho;

import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SmaliTypeFormatter;
import com.preemptive.dasho.TextValue;
import javax.annotation.Nullable;

public abstract class AbstractValueElement
implements TextValue {
    @Override
    public int hashCode() {
        return this.getString().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 instanceof TextValue) {
            return this.getString().equals(((TextValue)param1).getString());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull PriorityValue param1) {
        int v2 = HashHelper.compareInts(this.getTypeId(), param1.getTypeId());
        if (v2 != 0) {
            return v2;
        }
        return this.getString().compareTo(((TextValue)param1).getString());
    }

    @Override
    public int getTypeId() {
        return 23;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatValue(this);
    }
}

