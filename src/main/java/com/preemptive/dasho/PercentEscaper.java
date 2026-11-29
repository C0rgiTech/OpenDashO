package com.preemptive.dasho;

import com.preemptive.dasho.SurrogatePairHelper;

public class PercentEscaper
extends SurrogatePairHelper {
    private static final char[] PLUS_SIGN = new char[]{'+'};
    private static final char[] UPPER_HEX_DIGITS = "0123456789ABCDEF".toCharArray();
    private final boolean plusForSpace;
    private final boolean[] safeOctets;

    public PercentEscaper(String param1, boolean param2) {
        if (param1.matches(".*[0-9A-Za-z].*")) {
            throw new IllegalArgumentException("Alphanumeric characters are always 'safe' and should not be explicitly specified");
        }
        if (param2 && param1.contains(" ")) {
            throw new IllegalArgumentException("plusForSpace cannot be specified when space is a 'safe' character");
        }
        if (param1.contains("%")) {
            throw new IllegalArgumentException("The '%' character cannot be specified as 'safe'");
        }
        this.plusForSpace = param2;
        this.safeOctets = PercentEscaper.createSafeOctets(param1);
    }

    private static boolean[] createSafeOctets(String param0) {
        int v6;
        int v5;
        int v1 = 122;
        char[] v2 = param0.toCharArray();
        int v4 = v2.length;
        for (v5 = 0; v5 < v4; ++v5) {
            v6 = v2[v5];
            v1 = Math.max(v6, v1);
        }
        boolean[] v3 = new boolean[v1 + 1];
        for (v4 = 48; v4 <= 57; ++v4) {
            v3[v4] = true;
        }
        for (v4 = 65; v4 <= 90; ++v4) {
            v3[v4] = true;
        }
        for (v4 = 97; v4 <= 122; ++v4) {
            v3[v4] = true;
        }
        v5 = v2.length;
        v6 = 0;
        while (v6 < v5) {
            char v7 = v2[v6];
            v3[v7] = true;
            ++v6;
        }
        return v3;
    }

    @Override
    public int nextEscapeIndex(CharSequence param1, int param2, int param3) {
        char v4;
        while (param2 < param3 && (v4 = param1.charAt(param2)) < this.safeOctets.length && this.safeOctets[v4]) {
            ++param2;
        }
        return param2;
    }

    @Override
    public String escapeSurrogates(String param1) {
        int v3;
        block3: {
            char v4;
            int v2;
            block2: {
                v2 = param1.length();
                v3 = 0;
                if (!true) break block2;
                if (v3 >= v2) return param1;
                v4 = param1.charAt(v3);
                if (v4 >= this.safeOctets.length) return this.toValidIndex(param1, v3);
                if (!this.safeOctets[v4]) break block3;
            }
            do {
                ++v3;
                if (v3 >= v2) return param1;
                v4 = param1.charAt(v3);
                if (v4 >= this.safeOctets.length) return this.toValidIndex(param1, v3);
            } while (this.safeOctets[v4]);
        }
        return this.toValidIndex(param1, v3);
    }

    @Override
    public char[] escapeOctet(int param1) {
        if (param1 < this.safeOctets.length && this.safeOctets[param1]) {
            return null;
        }
        if (param1 == 32 && this.plusForSpace) {
            return PLUS_SIGN;
        }
        if (param1 <= 127) {
            char[] v2 = new char[3];
            v2[0] = 37;
            v2[2] = UPPER_HEX_DIGITS[param1 & 0xF];
            v2[1] = UPPER_HEX_DIGITS[param1 >>> 4];
            return v2;
        }
        if (param1 <= 2047) {
            char[] v2 = new char[6];
            v2[0] = 37;
            v2[3] = 37;
            v2[5] = UPPER_HEX_DIGITS[param1 & 0xF];
            v2[4] = UPPER_HEX_DIGITS[8 | (param1 >>>= 4) & 3];
            v2[2] = UPPER_HEX_DIGITS[(param1 >>>= 2) & 0xF];
            v2[1] = UPPER_HEX_DIGITS[0xC | (param1 >>>= 4)];
            return v2;
        }
        if (param1 <= 65535) {
            char[] v2 = new char[9];
            v2[0] = 37;
            v2[1] = 69;
            v2[3] = 37;
            v2[6] = 37;
            v2[8] = UPPER_HEX_DIGITS[param1 & 0xF];
            v2[7] = UPPER_HEX_DIGITS[8 | (param1 >>>= 4) & 3];
            v2[5] = UPPER_HEX_DIGITS[(param1 >>>= 2) & 0xF];
            v2[4] = UPPER_HEX_DIGITS[8 | (param1 >>>= 4) & 3];
            v2[2] = UPPER_HEX_DIGITS[param1 >>>= 2];
            return v2;
        }
        if (param1 > 0x10FFFF) {
            throw new IllegalArgumentException("Invalid unicode character value " + param1);
        }
        char[] v2 = new char[12];
        v2[0] = 37;
        v2[1] = 70;
        v2[3] = 37;
        v2[6] = 37;
        v2[9] = 37;
        v2[11] = UPPER_HEX_DIGITS[param1 & 0xF];
        v2[10] = UPPER_HEX_DIGITS[8 | (param1 >>>= 4) & 3];
        v2[8] = UPPER_HEX_DIGITS[(param1 >>>= 2) & 0xF];
        v2[7] = UPPER_HEX_DIGITS[8 | (param1 >>>= 4) & 3];
        v2[5] = UPPER_HEX_DIGITS[(param1 >>>= 2) & 0xF];
        v2[4] = UPPER_HEX_DIGITS[8 | (param1 >>>= 4) & 3];
        v2[2] = UPPER_HEX_DIGITS[(param1 >>>= 2) & 7];
        return v2;
    }
}

