package com.preemptive.dasho;

import com.preemptive.dasho.ObjectSupport;
import java.util.Arrays;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class ObjectEquality
extends ObjectSupport {
    public static boolean equal(@NullableDecl Object param0, @NullableDecl Object param1) {
        return param0 == param1 || param0 != null && param0.equals(param1);
    }

    public static int hash(Object ... param0) {
        return Arrays.hashCode(param0);
    }
}

