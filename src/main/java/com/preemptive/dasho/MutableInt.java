package com.preemptive.dasho;

import com.preemptive.dasho.BoxedNumberConstants;
import com.preemptive.dasho.ValueHolder;

public class MutableInt
extends Number
implements Comparable<MutableInt>,
ValueHolder<Number> {
    private static final long serialVersionUID = 512176391864L;
    private int value;

    public void setValue(int param1) {
        this.value = param1;
    }

    @Override
    public int intValue() {
        return this.value;
    }

    @Override
    public long longValue() {
        return this.value;
    }

    @Override
    public float floatValue() {
        return this.value;
    }

    @Override
    public double doubleValue() {
        return this.value;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof MutableInt)) return false;
        if (this.value != ((MutableInt)param1).intValue()) return false;
        return true;
    }

    public int hashCode() {
        return this.value;
    }

    @Override
    public int compareTo(MutableInt param1) {
        return BoxedNumberConstants.compare(this.value, param1.value);
    }

    public String toString() {
        return String.valueOf(this.value);
    }
}

