package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.collections.Ordering;
import java.io.Serializable;

public final class UsingToStringOrdering
extends Ordering<Object>
implements Serializable {
    public static final UsingToStringOrdering INSTANCE = new UsingToStringOrdering();
    private static final long serialVersionUID = 0L;

    @Override
    public int compare(Object param1, Object param2) {
        return param1.toString().compareTo(param2.toString());
    }

    private final Object readResolve() {
        return INSTANCE;
    }

    public String toString() {
        return "Ordering.usingToString()";
    }

    private UsingToStringOrdering() {
    }
}
