package com.preemptive.dasho.support.text;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;

public class CharsetSupport {
    public static Charset forName(String param0) throws UnsupportedEncodingException {
        if (param0 == null) {
            return null;
        }
        try {
            return Charset.forName(param0);
        }
        catch (UnsupportedCharsetException unsupportedCharsetException) {
            throw new UnsupportedEncodingException(param0);
        }
    }
}
