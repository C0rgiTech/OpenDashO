package com.preemptive.dasho;

import com.preemptive.dasho.BooleanComparator;
import com.preemptive.dasho.ValueHolder;
import java.io.Serializable;

public class MutableBoolean
implements ValueHolder<Boolean>,
Serializable,
Comparable<MutableBoolean> {
    private static final long serialVersionUID = -4830728138360036487L;
    private boolean currentValue;

    public MutableBoolean() {
    }

    public MutableBoolean(boolean param1) {
        this.currentValue = param1;
    }

    public void setValue(boolean param1) {
        this.currentValue = param1;
    }

    public void reset() {
        this.currentValue = false;
    }

    public boolean booleanValue() {
        return this.currentValue;
    }

    public boolean isTrue() {
        return this.currentValue;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof MutableBoolean)) return false;
        if (this.currentValue != ((MutableBoolean)param1).isTrue()) return false;
        return true;
    }

    public int hashCode() {
        int n;
        if (this.currentValue) {
            n = Boolean.TRUE.hashCode();
            return n;
        }
        n = Boolean.FALSE.hashCode();
        return n;
    }

    @Override
    public int compareTo(MutableBoolean param1) {
        return BooleanComparator.compare(this.currentValue, param1.currentValue);
    }

    public String toString() {
        return String.valueOf(this.currentValue);
    }
}

