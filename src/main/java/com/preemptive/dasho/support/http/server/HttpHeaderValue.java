package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.io.ByteBufferUtil;
import com.preemptive.dasho.support.collections.CharArrayTrieMap;
import com.preemptive.dasho.support.collections.HeaderMap;
import java.nio.ByteBuffer;
import java.util.EnumSet;
import org.eclipse.jetty.http.HttpHeader;

public enum HttpHeaderValue {
    CLOSE("close"),
    CHUNKED("chunked"),
    GZIP("gzip"),
    IDENTITY("identity"),
    KEEP_ALIVE("keep-alive"),
    CONTINUE_100("100-continue"),
    PROCESSING_102("102-processing"),
    ueiField("TE"),
    BYTES("bytes"),
    NO_CACHE("no-cache"),
    UPGRADE("Upgrade"),
    UNKNOWN("::UNKNOWN::");

    public static final HeaderMap<HttpHeaderValue> CACHE;
    private final String value;
    private final ByteBuffer buffer;
    private static EnumSet<HttpHeader> HEADER_CACHE;

    private HttpHeaderValue(String param3) {
        this.value = param3;
        this.buffer = ByteBufferUtil.wrap(param3);
    }

    public boolean checkBoolean(String param1) {
        return this.value.equalsIgnoreCase(param1);
    }

    public String asString() {
        return this.value;
    }

    public String toString() {
        return this.value;
    }

    static {
        CACHE = new CharArrayTrieMap<HttpHeaderValue>();
        HttpHeaderValue[] v0 = HttpHeaderValue.values();
        int v1 = v0.length;
        int v2 = 0;
        while (v2 < v1) {
            HttpHeaderValue v3 = v0[v2];
            if (v3 != UNKNOWN) {
                CACHE.put(v3.toString(), v3);
            }
            ++v2;
        }
        HEADER_CACHE = EnumSet.of(HttpHeader.CONNECTION, HttpHeader.TRANSFER_ENCODING, HttpHeader.CONTENT_ENCODING);
    }
}
