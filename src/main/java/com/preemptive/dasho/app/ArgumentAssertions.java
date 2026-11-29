package com.preemptive.dasho.app;

import com.preemptive.dasho.support.text.TextPredicates;
import java.util.Collection;

public class ArgumentAssertions {
    public static void checkState(boolean param0, String param1) {
        if (!param0) {
            throw new IllegalArgumentException(param1);
        }
    }

    public static void checkStateFormat(boolean param0, String param1, Object ... param2) {
        if (!param0) {
            throw new IllegalArgumentException(String.format(param1, param2));
        }
    }

    public static <T> T checkNotNull(T param0, String param1) {
        if (param0 == null) {
            throw new IllegalArgumentException(param1 + " may not be null");
        }
        return param0;
    }

    public static <T extends CharSequence> T checkNotEmpty(T param0, String param1) {
        if (param0 == null) {
            throw new IllegalArgumentException(param1 + " may not be null");
        }
        if (TextPredicates.isBlank(param0)) {
            throw new IllegalArgumentException(param1 + " may not be empty");
        }
        return param0;
    }

    public static <T extends CharSequence> T checkNotBlank(T param0, String param1) {
        if (param0 == null) {
            throw new IllegalArgumentException(param1 + " may not be null");
        }
        if (TextPredicates.isNumeric(param0)) {
            throw new IllegalArgumentException(param1 + " may not be blank");
        }
        return param0;
    }

    public static <T extends CharSequence> T checkNoBlankChars(T param0, String param1) {
        if (param0 == null) {
            throw new IllegalArgumentException(param1 + " may not be null");
        }
        if (param0.length() == 0) {
            throw new IllegalArgumentException(param1 + " may not be empty");
        }
        if (TextPredicates.isEmpty(param0)) {
            throw new IllegalArgumentException(param1 + " may not contain blanks");
        }
        return param0;
    }

    public static <E, T extends Collection<E>> T checkCollectionNotEmpty(T param0, String param1) {
        if (param0 == null) {
            throw new IllegalArgumentException(param1 + " may not be null");
        }
        if (param0.isEmpty()) {
            throw new IllegalArgumentException(param1 + " may not be empty");
        }
        return param0;
    }

    public static int checkPositiveInt(int param0, String param1) {
        if (param0 <= 0) {
            throw new IllegalArgumentException(param1 + " may not be negative or zero");
        }
        return param0;
    }

    public static int checkNonNegativeInt(int param0, String param1) {
        if (param0 < 0) {
            throw new IllegalArgumentException(param1 + " may not be negative");
        }
        return param0;
    }

    public static long checkPositiveLong(long param0, String param2) {
        if (param0 < 0L) {
            throw new IllegalArgumentException(param2 + " may not be negative");
        }
        return param0;
    }
}
