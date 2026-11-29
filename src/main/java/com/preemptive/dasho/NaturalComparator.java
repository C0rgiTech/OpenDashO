package com.preemptive.dasho;

import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.ReverseComparator;
import java.io.Serializable;

public final class NaturalComparator
extends Ordering<Comparable>
implements Serializable {
    public static final NaturalComparator INSTANCE = new NaturalComparator();
    private static final long serialVersionUID = 0L;

    @Override
    public int compare(Comparable param1, Comparable param2) {
        Preconditions.checkNotNull(param1);
        Preconditions.checkNotNull(param2);
        return param1.compareTo(param2);
    }

    @Override
    public Ordering<Comparable> reversed() {
        return ReverseComparator.INSTANCE;
    }

    private final Object readResolve() {
        return INSTANCE;
    }

    public String toString() {
        return "Ordering.natural()";
    }

    private NaturalComparator() {
    }
}

