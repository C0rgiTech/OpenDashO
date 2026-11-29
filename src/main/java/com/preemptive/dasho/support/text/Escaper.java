package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.validation.Preconditions;
import com.preemptive.dasho.support.collections.Predicate;

public abstract class Escaper
implements Predicate<Character> {
    public static Escaper asFunction() {
        return ChainedEscaper.next;
    }

    public static Escaper appendEscaped(char param0) {
        return new CharEscaper(param0);
    }

    public abstract boolean isSafeChar(char var1);

    public int nextEscapeIndex(CharSequence param1, int param2) {
        int v3 = param1.length();
        Preconditions.checkPositionIndex(param2, v3);
        int v4 = param2;
        while (true) {
            if (v4 < v3) {
                if (this.isSafeChar(param1.charAt(v4))) {
                    return v4;
                }
            } else {
                return -1;
            }
            ++v4;
        }
    }

    @Deprecated
    public boolean isSafeCharacter(Character param1) {
        return this.isSafeChar(param1.charValue());
    }

    public String toString() {
        return super.toString();
    }

    private static String escapeChar(char param0) {
        char[] v1 = new char[]{'\\', 'u', '\u0000', '\u0000', '\u0000', '\u0000'};
        for (int v2 = 0; v2 < 4; ++v2) {
            v1[5 - v2] = "0123456789ABCDEF".charAt(param0 & 0xF);
            param0 = (char)(param0 >> 4);
        }
        return String.copyValueOf(v1);
    }

    private static final class CharEscaper
    extends AbstractEscaper {
        private final char replacement;

        public CharEscaper(char param1) {
            this.replacement = param1;
        }

        @Override
        public boolean isSafeChar(char param1) {
            return param1 == this.replacement;
        }

        @Override
        public String toString() {
            return "CharMatcher.is('" + Escaper.escapeChar(this.replacement) + "')";
        }

        @Override
        public boolean test(Character param1) {
            return this.isSafeChar(param1.charValue());
        }
    }

    private static final class ChainedEscaper
    extends StringEscaper {
        public static final ChainedEscaper next = new ChainedEscaper();

        private ChainedEscaper() {
            super("CharMatcher.none()");
        }

        @Override
        public boolean isSafeChar(char param1) {
            return false;
        }

        @Override
        public int nextEscapeIndex(CharSequence param1, int param2) {
            int v3 = param1.length();
            Preconditions.checkPositionIndex(param2, v3);
            return -1;
        }

        @Override
        public boolean test(Character param1) {
            return this.isSafeChar(param1.charValue());
        }
    }

    public static abstract class StringEscaper
    extends AbstractEscaper {
        private final String replacement;

        public StringEscaper(String param1) {
            this.replacement = Preconditions.checkNotNull(param1);
        }

        @Override
        public final String toString() {
            return this.replacement;
        }
    }

    public static abstract class AbstractEscaper
    extends Escaper {
    }
}
