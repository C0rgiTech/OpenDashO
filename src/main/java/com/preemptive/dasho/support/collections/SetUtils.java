package com.preemptive.dasho.support.collections;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class SetUtils {
    public static <E> HashSet<E> newHashSet() {
        return new HashSet();
    }

    public static int hashCode(Set<?> param0) {
        int v1 = 0;
        Iterator<?> v2 = param0.iterator();
        while (v2.hasNext()) {
            var v3 = v2.next();
            v1 += v3 != null ? v3.hashCode() : 0;
            v1 = ~(~v1);
        }
        return v1;
    }

    public static boolean containsEqual(Set<?> param0, @NullableDecl Object param1) {
        if (param0 == param1) {
            return true;
        }
        if (!(param1 instanceof Set)) return false;
        Set v2 = (Set)param1;
        try {
            if (param0.size() != v2.size()) return false;
            if (!param0.containsAll(v2)) return false;
            return true;
        }
        catch (ClassCastException | NullPointerException runtimeException) {
            return false;
        }
    }
}
