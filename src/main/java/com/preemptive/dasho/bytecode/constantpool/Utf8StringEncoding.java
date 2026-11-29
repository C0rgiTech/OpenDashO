package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.support.text.TextCodec2;
import java.io.UnsupportedEncodingException;

public final class Utf8StringEncoding
extends TextCodec2 {
    private static final String DISPLAY_NAME = "UTF8";
    private static final String CHARACTER_SET_NAME = "Any Character";

    public Utf8StringEncoding(int param1) {
        super("utf8", "UTF-8", param1);
    }

    @Override
    public String getCharacterSetName() {
        return "Any Character";
    }

    @Override
    public int getEncodingKind() {
        return 8;
    }

    @Override
    public byte[] encode(String param1) {
        byte[] byArray;
        try {
            byArray = param1.getBytes("UTF8");
        }
        catch (UnsupportedEncodingException v2) {
            throw new RuntimeException(v2);
        }
        return byArray;
    }

    @Override
    public String decode(byte[] param1) {
        String string;
        try {
            string = new String(param1, "UTF8");
        }
        catch (UnsupportedEncodingException v2) {
            throw new RuntimeException(v2);
        }
        return string;
    }

    @Override
    public int getMaxEncodedLength(String param1) {
        return -1;
    }
}
