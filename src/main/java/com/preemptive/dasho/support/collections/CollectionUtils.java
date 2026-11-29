package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.validation.Preconditions5;
import java.util.Collection;

public final class CollectionUtils {
    public static StringBuilder newBuilder(int param0) {
        Preconditions5.checkNonnegative(param0, "size");
        return new StringBuilder((int)Math.min((long)param0 * 8L, 0x40000000L));
    }

    public static <T> Collection<T> asCollection(Iterable<T> param0) {
        return (Collection)param0;
    }
}
