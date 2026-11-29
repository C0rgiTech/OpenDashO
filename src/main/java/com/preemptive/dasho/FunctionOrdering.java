package com.preemptive.dasho;

import com.preemptive.dasho.Function;
import com.preemptive.dasho.ObjectEquality;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions;
import java.io.Serializable;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class FunctionOrdering<F, T>
extends Ordering<F>
implements Serializable {
    public final Function<F, ? extends T> function;
    public final Ordering<T> ordering;
    private static final long serialVersionUID = 0L;

    public FunctionOrdering(Function<F, ? extends T> param1, Ordering<T> param2) {
        this.function = Preconditions.checkNotNull(param1);
        this.ordering = Preconditions.checkNotNull(param2);
    }

    @Override
    public int compare(F param1, F param2) {
        return this.ordering.compare(this.function.apply(param1), this.function.apply(param2));
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof FunctionOrdering)) return false;
        FunctionOrdering v2 = (FunctionOrdering)param1;
        if (!this.function.equals(v2.function)) return false;
        if (!this.ordering.equals(v2.ordering)) return false;
        return true;
    }

    public int hashCode() {
        return ObjectEquality.hash(this.function, this.ordering);
    }

    public String toString() {
        return this.ordering + ".onResultOf(" + this.function + ")";
    }
}

