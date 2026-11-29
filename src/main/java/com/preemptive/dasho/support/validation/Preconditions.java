package com.preemptive.dasho.support.validation;

import com.preemptive.dasho.support.text.LenientFormatter;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class Preconditions {
    public static void checkArgument(boolean param0) {
        if (!param0) {
            throw new IllegalArgumentException();
        }
    }

    public static void checkStateWithError(boolean param0, @NullableDecl Object param1) {
        if (!param0) {
            throw new IllegalArgumentException(String.valueOf(param1));
        }
    }

    public static void checkStateWithIntTemplate(boolean param0, @NullableDecl String param1, int param2) {
        if (!param0) {
            throw new IllegalArgumentException(LenientFormatter.lenientFormat(param1, param2));
        }
    }

    public static void checkArgumentWithTemplate(boolean param0, @NullableDecl String param1, @NullableDecl Object param2) {
        if (!param0) {
            throw new IllegalArgumentException(LenientFormatter.lenientFormat(param1, param2));
        }
    }

    public static void checkArgumentWithTwoTemplates(boolean param0, @NullableDecl String param1, @NullableDecl Object param2, @NullableDecl Object param3) {
        if (!param0) {
            throw new IllegalArgumentException(LenientFormatter.lenientFormat(param1, param2, param3));
        }
    }

    public static void checkState(boolean param0) {
        if (!param0) {
            throw new IllegalStateException();
        }
    }

    public static void checkArgumentWithError(boolean param0, @NullableDecl Object param1) {
        if (!param0) {
            throw new IllegalStateException(String.valueOf(param1));
        }
    }

    @NonNullDecl
    public static <T> T checkNotNull(@NonNullDecl T param0) {
        if (param0 == null) {
            throw new NullPointerException();
        }
        return param0;
    }

    @NonNullDecl
    public static <T> T checkNotNullWithMessage(@NonNullDecl T param0, @NullableDecl Object param1) {
        if (param0 == null) {
            throw new NullPointerException(String.valueOf(param1));
        }
        return param0;
    }

    public static int checkElementIndex(int param0, int param1) {
        return Preconditions.checkPositionIndexWithDesc(param0, param1, "index");
    }

    public static int checkPositionIndexWithDesc(int param0, int param1, @NullableDecl String param2) {
        if (param0 < 0 || param0 >= param1) {
            throw new IndexOutOfBoundsException(Preconditions.badPositionIndex(param0, param1, param2));
        }
        return param0;
    }

    private static String badPositionIndex(int param0, int param1, @NullableDecl String param2) {
        if (param0 < 0) {
            return LenientFormatter.lenientFormat("%s (%s) must not be negative", param2, param0);
        }
        if (param1 >= 0) {
            return LenientFormatter.lenientFormat("%s (%s) must be less than size (%s)", param2, param0, param1);
        }
        throw new IllegalArgumentException("negative size: " + param1);
    }

    public static int checkPositionIndex(int param0, int param1) {
        return Preconditions.checkElementIndexWithDesc(param0, param1, "index");
    }

    public static int checkElementIndexWithDesc(int param0, int param1, @NullableDecl String param2) {
        if (param0 < 0 || param0 > param1) {
            throw new IndexOutOfBoundsException(Preconditions.badElementIndex(param0, param1, param2));
        }
        return param0;
    }

    private static String badElementIndex(int param0, int param1, @NullableDecl String param2) {
        if (param0 < 0) {
            return LenientFormatter.lenientFormat("%s (%s) must not be negative", param2, param0);
        }
        if (param1 >= 0) {
            return LenientFormatter.lenientFormat("%s (%s) must not be greater than size (%s)", param2, param0, param1);
        }
        throw new IllegalArgumentException("negative size: " + param1);
    }

    public static void checkPositionIndexes(int param0, int param1, int param2) {
        if (param0 >= 0 && param1 >= param0) {
            if (param1 <= param2) {
                return;
            }
        }
        throw new IndexOutOfBoundsException(Preconditions.badPositionIndexes(param0, param1, param2));
    }

    private static String badPositionIndexes(int param0, int param1, int param2) {
        if (param0 < 0) return Preconditions.badElementIndex(param0, param2, "start index");
        if (param0 > param2) {
            return Preconditions.badElementIndex(param0, param2, "start index");
        }
        if (param1 < 0) return Preconditions.badElementIndex(param1, param2, "end index");
        if (param1 > param2) {
            return Preconditions.badElementIndex(param1, param2, "end index");
        }
        return LenientFormatter.lenientFormat("end index (%s) must not be less than start index (%s)", param1, param0);
    }
}
