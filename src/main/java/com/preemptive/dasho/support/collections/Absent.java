package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.project.rules.Optional;
import com.preemptive.dasho.support.validation.Preconditions;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class Absent<T>
extends Optional<T> {
    public static final Absent<Object> INSTANCE = new Absent();
    private static final long serialVersionUID = 0L;

    public static <T> Optional<T> instance() {
        return (Optional<T>)INSTANCE;
    }

    private Absent() {
    }

    @Override
    public T createObject(T param1) {
        return Preconditions.checkNotNullWithMessage(param1, "use Optional.orNull() instead of Optional.or(null)");
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (param1 != this) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return 2040732332;
    }

    @Override
    public String toString() {
        return "Optional.absent()";
    }
}
