package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.collections.CharArrayTrieMap;
import com.preemptive.dasho.support.collections.HeaderMap;
import com.preemptive.dasho.support.text.StringCache;
import java.nio.ByteBuffer;

public enum HttpVersion {
    HTTP_0_9("HTTP/0.9", 9),
    HTTP_1_0("HTTP/1.0", 10),
    HTTP_1_1("HTTP/1.1", 11),
    HTTP_2_0("HTTP/2.0", 20);

    public static final HeaderMap<HttpVersion> protocol;
    private final String versionLabel;
    private final byte[] bytes;
    private final ByteBuffer byteBuffer;
    private final int versionCode;

    public static HttpVersion parse(byte[] param0, int param1, int param2) {
        int v3 = param2 - param1;
        if (v3 < 9) {
            return null;
        }
        if (param0[param1 + 4] != 47) return null;
        if (param0[param1 + 6] != 46) return null;
        if (!Character.isWhitespace((char)param0[param1 + 8])) return null;
        if (param0[param1] != 72 || param0[param1 + 1] != 84 || param0[param1 + 2] != 84 || param0[param1 + 3] != 80) {
            if (param0[param1] != 104) return null;
            if (param0[param1 + 1] != 116) return null;
            if (param0[param1 + 2] != 116) return null;
            if (param0[param1 + 3] != 112) return null;
        }
        switch (param0[param1 + 5]) {
            case 50: {
                switch (param0[param1 + 7]) {
                    case 48: {
                        return HTTP_2_0;
                    }
                }
                return null;
            }
            default: {
                return null;
            }
            case 49:
        }
        switch (param0[param1 + 7]) {
            default: {
                return null;
            }
            case 48: {
                return HTTP_1_0;
            }
            case 49:
        }
        return HTTP_1_1;
    }

    public static HttpVersion parseBuffer(ByteBuffer param0) {
        if (param0.hasArray()) {
            return HttpVersion.parse(param0.array(), param0.arrayOffset() + param0.position(), param0.arrayOffset() + param0.limit());
        }
        return null;
    }

    private HttpVersion(String param3, int param4) {
        this.versionLabel = param3;
        this.bytes = StringCache.decodeHex(param3);
        this.byteBuffer = ByteBuffer.wrap(this.bytes);
        this.versionCode = param4;
    }

    public ByteBuffer toBuffer() {
        return this.byteBuffer.asReadOnlyBuffer();
    }

    public int getVersionCode() {
        return this.versionCode;
    }

    public boolean isCompatible(String param1) {
        return this.versionLabel.equalsIgnoreCase(param1);
    }

    public String asString() {
        return this.versionLabel;
    }

    public String toString() {
        return this.versionLabel;
    }

    static {
        protocol = new CharArrayTrieMap<HttpVersion>();
        for (HttpVersion v3 : HttpVersion.values()) {
            protocol.put(v3.toString(), v3);
        }
    }
}
