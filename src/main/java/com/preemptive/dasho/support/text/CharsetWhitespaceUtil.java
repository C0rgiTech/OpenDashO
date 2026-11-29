package com.preemptive.dasho.support.text;

import com.preemptive.dasho.bytecode.constantpool.CharsetConstants;
import java.nio.charset.Charset;

public final class CharsetWhitespaceUtil {
    public static final Charset UTF_8 = CharsetConstants.ISO_8859_1;
    public static final Charset ISO_8859_1 = CharsetConstants.US_ASCII;

    public static boolean isWhitespace(char param0) {
        if (param0 == ' ') return true;
        if (param0 == '\t') return true;
        if (param0 == '\r') return true;
        if (param0 != '\n') return false;
        return true;
    }
}
