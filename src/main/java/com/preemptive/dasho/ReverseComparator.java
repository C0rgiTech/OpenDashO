package com.preemptive.dasho;

import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions;
import java.io.Serializable;

public final class ReverseComparator
extends Ordering<Comparable>
implements Serializable {
    public static final ReverseComparator INSTANCE = new ReverseComparator();
    private static final long serialVersionUID = 0L;

    @Override
    public int compare(Comparable param1, Comparable param2) {
        Preconditions.checkNotNull(param1);
        if (param1 == param2) {
            return 0;
        }
        return param2.compareTo(param1);
    }

    @Override
    public Ordering reversed() {
        return Ordering.natural();
    }

    private final Object readResolve() {
        return INSTANCE;
    }

    public String toString() {
        return "Ordering.natural().reverse()";
    }

    private ReverseComparator() {
    }
}

