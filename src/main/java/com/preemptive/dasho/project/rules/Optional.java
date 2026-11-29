package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.collections.Absent;
import com.preemptive.dasho.support.collections.Present;
import java.io.Serializable;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class Optional<T>
implements Serializable {
    private static final long serialVersionUID = 0L;

    public static <T> Optional<T> absent() {
        return Absent.instance();
    }

    public static <T> Optional<T> fromNullable(@NullableDecl T param0) {
        if (param0 == null) {
            return Optional.absent();
        }
        return new Present<T>(param0);
    }

    public abstract T createObject(T var1);

    public abstract boolean equals(@NullableDecl Object var1);

    public abstract int hashCode();

    public abstract String toString();
}
