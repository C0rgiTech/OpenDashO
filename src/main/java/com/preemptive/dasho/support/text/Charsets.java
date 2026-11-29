package com.preemptive.dasho.support.text;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

public class Charsets {
    private static final SortedMap<String, Charset> CHARSETS;
    @Deprecated
    public static final Charset ISO_8859_1;
    @Deprecated
    public static final Charset US_ASCII;
    @Deprecated
    public static final Charset UTF_16;
    @Deprecated
    public static final Charset UTF_16BE;
    @Deprecated
    public static final Charset UTF_16LE;
    @Deprecated
    public static final Charset UTF_8;

    public static Charset toCharset(Charset param0) {
        Charset charset;
        if (param0 == null) {
            charset = Charset.defaultCharset();
            return charset;
        }
        charset = param0;
        return charset;
    }

    static {
        TreeMap<String, Charset> v0 = new TreeMap<String, Charset>(String.CASE_INSENSITIVE_ORDER);
        v0.put(StandardCharsets.ISO_8859_1.name(), StandardCharsets.ISO_8859_1);
        v0.put(StandardCharsets.US_ASCII.name(), StandardCharsets.US_ASCII);
        v0.put(StandardCharsets.UTF_16.name(), StandardCharsets.UTF_16);
        v0.put(StandardCharsets.UTF_16BE.name(), StandardCharsets.UTF_16BE);
        v0.put(StandardCharsets.UTF_16LE.name(), StandardCharsets.UTF_16LE);
        v0.put(StandardCharsets.UTF_8.name(), StandardCharsets.UTF_8);
        CHARSETS = Collections.unmodifiableSortedMap(v0);
        ISO_8859_1 = StandardCharsets.ISO_8859_1;
        US_ASCII = StandardCharsets.US_ASCII;
        UTF_16 = StandardCharsets.UTF_16;
        UTF_16BE = StandardCharsets.UTF_16BE;
        UTF_16LE = StandardCharsets.UTF_16LE;
        UTF_8 = StandardCharsets.UTF_8;
    }
}
