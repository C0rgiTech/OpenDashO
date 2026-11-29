package com.preemptive.dasho;

import com.preemptive.dasho.JsonElement;

public final class UnitValue
extends JsonElement {
    public static final UnitValue INSTANCE = new UnitValue();

    @Deprecated
    public UnitValue() {
    }

    public int hashCode() {
        return UnitValue.class.hashCode();
    }

    public boolean equals(Object param1) {
        if (this == param1) return true;
        if (!(param1 instanceof UnitValue)) return false;
        return true;
    }
}

