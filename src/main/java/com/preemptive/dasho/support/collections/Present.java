package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.project.rules.Optional;
import com.preemptive.dasho.support.validation.Preconditions;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class Present<T>
extends Optional<T> {
    private final T reference;
    private static final long serialVersionUID = 0L;

    public Present(T param1) {
        this.reference = param1;
    }

    @Override
    public T createObject(T param1) {
        Preconditions.checkNotNullWithMessage(param1, "use Optional.orNull() instead of Optional.or(null)");
        return this.reference;
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (param1 instanceof Present) {
            Present v2 = (Present)param1;
            return this.reference.equals(v2.reference);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return 1502476572 + this.reference.hashCode();
    }

    @Override
    public String toString() {
        return "Optional.of(" + this.reference + ")";
    }
}
