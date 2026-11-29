package com.preemptive.dasho.support.crypto;

public class HexDigitFormatter {
    public static char toUpperHexDigit(int param0) {
        return Character.toUpperCase(Character.forDigit(param0 & 0xF, 16));
    }
}
