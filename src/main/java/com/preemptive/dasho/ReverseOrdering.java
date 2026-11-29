package com.preemptive.dasho;

import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions;
import java.io.Serializable;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class ReverseOrdering<T>
extends Ordering<T>
implements Serializable {
    public final Ordering<? super T> forwardOrdering;
    private static final long serialVersionUID = 0L;

    public ReverseOrdering(Ordering<? super T> param1) {
        this.forwardOrdering = Preconditions.checkNotNull(param1);
    }

    @Override
    public int compare(T param1, T param2) {
        return this.forwardOrdering.compare(param2, param1);
    }

    @Override
    public Ordering<T> reversed() {
        return (Ordering<T>)(Ordering)this.forwardOrdering;
    }

    public int hashCode() {
        return -this.forwardOrdering.hashCode();
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (param1 == this) {
            return true;
        }
        if (param1 instanceof ReverseOrdering) {
            ReverseOrdering v2 = (ReverseOrdering)param1;
            return this.forwardOrdering.equals(v2.forwardOrdering);
        }
        return false;
    }

    public String toString() {
        return this.forwardOrdering + ".reverse()";
    }
}

