package com.preemptive.dasho.engine.strings;

public final class StringObfuscator2 {
    private static volatile String encodedKey;

    public static void encodeString(String param0, boolean param1) {
        if (param0 != null && param0.indexOf(46) > 0) {
            encodedKey = param0.replace('.', param1 ? (char)'&' : '_');
            return;
        }
        String v2 = param0 != null ? param0 : "";
        encodedKey = v2 + (param1 ? "&" : "_") + System.currentTimeMillis();
    }

    public static boolean isEncoded() {
        if (encodedKey == null) return false;
        if (encodedKey.indexOf(38) <= 0) return false;
        return true;
    }
}
