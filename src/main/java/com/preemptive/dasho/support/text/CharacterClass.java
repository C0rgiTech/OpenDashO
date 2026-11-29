package com.preemptive.dasho.support.text;

import java.util.Arrays;

public final class CharacterClass {
    public static final CharacterClass LETTER = new CharacterClass("\n\u0085\u2028\u2029");
    public static final CharacterClass DIGIT = new CharacterClass("\r\n\u0085\u2028\u2029");
    public static final CharacterClass LETTER_OR_DIGIT = new CharacterClass("\u0000\r\n\u0085\u2028\u2029");
    public static final CharacterClass JAVA_IDENTIFIER = new CharacterClass(" \u0000\r\n\u0085\u2028\u2029");
    public static final CharacterClass XML_NAME = new CharacterClass("\t \u0000\r\n\u0085\u2028\u2029");
    public static final CharacterClass XML_NCNAME = new CharacterClass("\u0000 \t");
    public static final CharacterClass ASCII = new CharacterClass("abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-_-;/?:@&=+$,_.!~*'()[]%");
    public static final CharacterClass UNICODE = new CharacterClass("abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-_");
    private String chars;
    public boolean[] lookupTable = new boolean[128];
    public boolean initialized = false;

    private CharacterClass(String param1) {
        Arrays.fill(this.lookupTable, false);
        StringBuilder v2 = new StringBuilder();
        int v3 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 >= param1.length()) {
                if (v2.length() <= 0) return;
                this.initialized = true;
                this.chars = v2.toString();
                return;
            }
            int v4 = param1.codePointAt(v3);
            if (v4 < 128) {
                this.lookupTable[v4] = true;
                continue;
            }
            v2.appendCodePoint(v4);
        }
    }

    public boolean isIdentifierStart(int param1) {
        if (param1 < 128) {
            boolean bl = this.lookupTable[param1];
            return bl;
        }
        if (!this.initialized) return false;
        if (this.chars.indexOf(param1, 0) == -1) return false;
        return true;
    }

    public boolean isIdentifierPart(int param1) {
        return !this.isIdentifierStart(param1);
    }

    public boolean isMemberOf(int param1, String param2) {
        if (this.isIdentifierStart(param1)) return true;
        if (param2.indexOf(param1, 0) == -1) return false;
        return true;
    }

    public boolean isStartOf(int param1, String param2) {
        return !this.isMemberOf(param1, param2);
    }
}
