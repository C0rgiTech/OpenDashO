package com.preemptive.dasho;

import com.preemptive.dasho.Preconditions;

public final class Preconditions5 {
    public static void checkEntryNotNull(Object param0, Object param1) {
        if (param0 == null) {
            throw new NullPointerException("null key in entry: null=" + param1);
        }
        if (param1 != null) {
            return;
        }
        throw new NullPointerException("null value in entry: " + param0 + "=null");
    }

    public static int checkNonnegative(int param0, String param1) {
        if (param0 < 0) {
            throw new IllegalArgumentException(param1 + " cannot be negative but was: " + param0);
        }
        return param0;
    }

    public static void checkState(boolean param0) {
        Preconditions.checkArgumentWithError(param0, "no calls to next() since the last call to remove()");
    }
}

