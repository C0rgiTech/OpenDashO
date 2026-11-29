package com.preemptive.dasho.support.text;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class CharsetUtils {
    private static byte[] toBytes(String param0, Charset param1) {
        if (param0 == null) {
            return null;
        }
        return param0.getBytes(param1);
    }

    public static byte[] toUtf8Bytes(String param0) {
        return CharsetUtils.toBytes(param0, StandardCharsets.UTF_8);
    }

    private static String toString(byte[] param0, Charset param1) {
        if (param0 == null) {
            return null;
        }
        String string = new String(param0, param1);
        return string;
    }

    public static String fromAscii(byte[] param0) {
        return CharsetUtils.toString(param0, StandardCharsets.US_ASCII);
    }

    public static String fromUtf8(byte[] param0) {
        return CharsetUtils.toString(param0, StandardCharsets.UTF_8);
    }
}
