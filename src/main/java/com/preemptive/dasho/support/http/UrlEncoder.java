package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.crypto.Base64Codec;
import com.preemptive.dasho.support.text.ByteCodec;
import com.preemptive.dasho.support.text.CharsetUtils;
import com.preemptive.dasho.support.text.DecoderState;
import com.preemptive.dasho.support.crypto.HexDigitFormatter;
import com.preemptive.dasho.support.logging.ScanException;
import com.preemptive.dasho.support.text.TextCodec;
import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.util.BitSet;

public class UrlEncoder
implements TextCodec,
ByteCodec,
Base64Codec,
DecoderState {
    @Deprecated
    public volatile String charsetName;
    @Deprecated
    public static final BitSet DEFAULT_SAFE;
    private static final BitSet SAFE;

    public UrlEncoder() {
        this("UTF-8");
    }

    public UrlEncoder(String param1) {
        this.charsetName = param1;
    }

    public static final byte[] encode(BitSet param0, byte[] param1) {
        if (param1 == null) {
            return null;
        }
        if (param0 == null) {
            param0 = SAFE;
        }
        ByteArrayOutputStream v2 = new ByteArrayOutputStream();
        int v3 = param1.length;
        int v4 = 0;
        while (v4 < v3) {
            int v5 = param1[v4];
            int v6 = v5;
            if (v6 < 0) {
                v6 = 256 + v6;
            }
            if (param0.get(v6)) {
                if (v6 == 32) {
                    v6 = 43;
                }
                v2.write(v6);
            } else {
                v2.write(37);
                char v7 = HexDigitFormatter.toUpperHexDigit(v6 >> 4);
                char v8 = HexDigitFormatter.toUpperHexDigit(v6);
                v2.write(v7);
                v2.write(v8);
            }
            ++v4;
        }
        return v2.toByteArray();
    }

    public byte[] encodeWithDefaults(byte[] param1) {
        return UrlEncoder.encode(SAFE, param1);
    }

    public String encodeString(String param1, String param2) throws UnsupportedEncodingException {
        if (param1 == null) {
            return null;
        }
        return CharsetUtils.fromAscii(this.encodeWithDefaults(param1.getBytes(param2)));
    }

    public String encodeUtf8(String param1) throws ScanException {
        if (param1 == null) {
            return null;
        }
        try {
            return this.encodeString(param1, this.getCharsetName());
        }
        catch (UnsupportedEncodingException v2) {
            throw new ScanException(v2.getMessage(), v2);
        }
    }

    public String getCharsetName() {
        return this.charsetName;
    }

    static {
        int v0;
        SAFE = new BitSet(256);
        for (v0 = 97; v0 <= 122; ++v0) {
            SAFE.set(v0);
        }
        for (v0 = 65; v0 <= 90; ++v0) {
            SAFE.set(v0);
        }
        for (v0 = 48; v0 <= 57; ++v0) {
            SAFE.set(v0);
        }
        SAFE.set(45);
        SAFE.set(95);
        SAFE.set(46);
        SAFE.set(42);
        SAFE.set(32);
        DEFAULT_SAFE = (BitSet)SAFE.clone();
    }
}
