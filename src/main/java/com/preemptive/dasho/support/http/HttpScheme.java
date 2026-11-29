package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.ByteBufferUtil;
import com.preemptive.dasho.support.collections.CharArrayTrieMap;
import com.preemptive.dasho.support.collections.HeaderMap;
import java.nio.ByteBuffer;

public enum HttpScheme {
    HTTP("http"),
    HTTPS("https"),
    WEBSOCKET("ws"),
    SECURE_WEBSOCKET("wss");

    public static final HeaderMap<HttpScheme> BY_NAME;
    private final String scheme;
    private final ByteBuffer schemeBytes;

    private HttpScheme(String param3) {
        this.scheme = param3;
        this.schemeBytes = ByteBufferUtil.wrap(param3);
    }

    public boolean matchesName(String param1) {
        if (param1 == null) return false;
        if (!this.scheme.equalsIgnoreCase(param1)) return false;
        return true;
    }

    public String getScheme() {
        return this.scheme;
    }

    public String toString() {
        return this.scheme;
    }

    static {
        BY_NAME = new CharArrayTrieMap<HttpScheme>();
        HttpScheme[] v0 = HttpScheme.values();
        int v1 = v0.length;
        int v2 = 0;
        while (v2 < v1) {
            HttpScheme v3 = v0[v2];
            BY_NAME.put(v3.getScheme(), v3);
            ++v2;
        }
    }
}
