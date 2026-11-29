package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.validation.Preconditions;
import java.io.Serializable;
import java.util.Comparator;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class ComparatorOrdering<T>
extends Ordering<T>
implements Serializable {
    public final Comparator<T> comparator;
    private static final long serialVersionUID = 0L;

    public ComparatorOrdering(Comparator<T> param1) {
        this.comparator = Preconditions.checkNotNull(param1);
    }

    @Override
    public int compare(T param1, T param2) {
        return this.comparator.compare(param1, param2);
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof ComparatorOrdering)) {
            return false;
        }
        ComparatorOrdering v2 = (ComparatorOrdering)param1;
        return this.comparator.equals(v2.comparator);
    }

    public int hashCode() {
        return this.comparator.hashCode();
    }

    public String toString() {
        return this.comparator.toString();
    }
}
