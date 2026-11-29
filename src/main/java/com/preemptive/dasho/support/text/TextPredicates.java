package com.preemptive.dasho.support.text;

public final class TextPredicates {
    public static boolean isBlank(CharSequence param0) {
        if (param0 == null) {
            return true;
        }
        if (param0.length() != 0) return false;
        return true;
    }

    public static boolean isNumeric(CharSequence param0) {
        if (param0 == null) {
            return true;
        }
        int v1 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v1;
            }
            if (v1 < param0.length()) continue;
            return true;
        } while (Character.isWhitespace(param0.charAt(v1)));
        return false;
    }

    public static boolean isEmpty(CharSequence param0) {
        if (param0 == null) {
            return false;
        }
        int v1 = 0;
        while (v1 < param0.length()) {
            if (Character.isWhitespace(param0.charAt(v1))) {
                return true;
            }
            ++v1;
        }
        return false;
    }
}
