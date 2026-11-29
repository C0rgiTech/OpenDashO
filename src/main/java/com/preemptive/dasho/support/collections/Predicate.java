package com.preemptive.dasho.support.collections;

import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public interface Predicate<T> {
    public boolean test(@NullableDecl T var1);

    public boolean equals(@NullableDecl Object var1);
}
