package com.preemptive.dasho;

import com.preemptive.dasho.AlphabetLicenseKey;
import com.preemptive.dasho.Utf8StringEncoding;
import java.util.HashMap;

public abstract class TextCodec2 {
    public static final int MAX_CODE;
    public static final TextCodec2[] ALL_CODECS;
    public static final HashMap<String, TextCodec2> CODEC_BY_NAME;
    public final String codecName;
    public final String description;
    public final int code;

    public static TextCodec2 defaultCodec() {
        return ALL_CODECS[0];
    }

    public static String defaultCodecName() {
        return ALL_CODECS[0].getCodecName();
    }

    public static TextCodec2 forName(String param0) {
        return CODEC_BY_NAME.get(param0);
    }

    public static TextCodec2 forCode(int param0) {
        if (param0 < 0) return null;
        if (param0 > MAX_CODE) return null;
        TextCodec2 textCodec2 = ALL_CODECS[param0];
        return textCodec2;
    }

    public static TextCodec2[] allCodecs() {
        int v0 = ALL_CODECS.length;
        TextCodec2[] v1 = new TextCodec2[v0];
        System.arraycopy(ALL_CODECS, 0, v1, 0, v0);
        return v1;
    }

    public TextCodec2(String param1, String param2, int param3) {
        this.codecName = param1;
        this.code = param3;
        this.description = param2;
    }

    public final String getCodecName() {
        return this.codecName;
    }

    public final String getDescription() {
        return this.description;
    }

    public final int getCode() {
        return this.code;
    }

    public abstract String getCharacterSetName();

    public abstract int getEncodingKind();

    public abstract String decode(byte[] var1);

    public abstract byte[] encode(String var1);

    public abstract int getMaxEncodedLength(String var1);

    static {
        CODEC_BY_NAME = new HashMap();
        ALL_CODECS = new TextCodec2[5];
        TextCodec2.ALL_CODECS[0] = new AlphabetLicenseKey("6bit-a", "6 bit Uppercase Alphanumeric and Symbols", 0, " ABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789!@#$%^&*(){}=+_,./<>?\\\"|");
        TextCodec2.ALL_CODECS[1] = new AlphabetLicenseKey("6bit-b", "6 bit Alphanumeric", 1, " ABCDEFGHIJKLMNOPQRSTUVWXYZ-abcdefghijklmnopqrstuvwxyz0123456789");
        TextCodec2.ALL_CODECS[2] = new AlphabetLicenseKey("7bit-a", "7 bit Alphanumeric and Symbols", 2, " ABCDEFGHIJKLMNOPQRSTUVWXYZ-abcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*(){}=+_,./<>?\\\"|");
        TextCodec2.ALL_CODECS[3] = new AlphabetLicenseKey("4bit-a", "4 bit Hexadecimal", 3, "0123456789ABCDEF");
        TextCodec2.ALL_CODECS[4] = new Utf8StringEncoding(4);
        MAX_CODE = ALL_CODECS.length - 1;
        for (TextCodec2 v3 : ALL_CODECS) {
            CODEC_BY_NAME.put(v3.getCodecName(), v3);
        }
    }
}

