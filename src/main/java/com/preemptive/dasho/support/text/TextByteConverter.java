package com.preemptive.dasho.support.text;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.bytecode.constantpool.CharsetConstants;
import java.io.UnsupportedEncodingException;

public final class TextByteConverter {
    public static byte[] toBytes(String param0, String param1) {
        ArgumentAssertions.checkNotNull(param0, "Input");
        ArgumentAssertions.checkNotEmpty(param1, "Charset");
        try {
            return param0.getBytes(param1);
        }
        catch (UnsupportedEncodingException unsupportedEncodingException) {
            return param0.getBytes();
        }
    }

    public static byte[] toBytesDefaultCharset(String param0) {
        ArgumentAssertions.checkNotNull(param0, "Input");
        return param0.getBytes(CharsetConstants.US_ASCII);
    }
}
