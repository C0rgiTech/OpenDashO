package org.eclipse.jetty.http;

import com.preemptive.dasho.support.collections.CharArrayTrieMap;
import com.preemptive.dasho.support.collections.HeaderMap;
import com.preemptive.dasho.support.text.StringCache;
import java.nio.ByteBuffer;

public enum HttpHeader {
    CONNECTION("Connection"),
    CACHE_CONTROL("Cache-Control"),
    DATE("Date"),
    PRAGMA("Pragma"),
    PROXY_CONNECTION("Proxy-Connection"),
    TRAILER("Trailer"),
    TRANSFER_ENCODING("Transfer-Encoding"),
    UPGRADE("Upgrade"),
    VIA("Via"),
    WARNING("Warning"),
    NEGOTIATE("Negotiate"),
    ALLOW("Allow"),
    CONTENT_ENCODING("Content-Encoding"),
    CONTENT_LANGUAGE("Content-Language"),
    CONTENT_LENGTH("Content-Length"),
    CONTENT_LOCATION("Content-Location"),
    CONTENT_MD5("Content-MD5"),
    CONTENT_RANGE("Content-Range"),
    CONTENT_TYPE("Content-Type"),
    EXPIRES("Expires"),
    LAST_MODIFIED("Last-Modified"),
    ACCEPT("Accept"),
    ACCEPT_CHARSET("Accept-Charset"),
    ACCEPT_ENCODING("Accept-Encoding"),
    ACCEPT_LANGUAGE("Accept-Language"),
    AUTHORIZATION("Authorization"),
    EXPECT("Expect"),
    FORWARDED("Forwarded"),
    FROM("From"),
    HOST("Host"),
    IF_MATCH("If-Match"),
    IF_MODIFIED_SINCE("If-Modified-Since"),
    IF_NONE_MATCH("If-None-Match"),
    IF_RANGE("If-Range"),
    IF_UNMODIFIED_SINCE("If-Unmodified-Since"),
    KEEP_ALIVE("Keep-Alive"),
    MAX_FORWARDS("Max-Forwards"),
    PROXY_AUTHORIZATION("Proxy-Authorization"),
    RANGE("Range"),
    REQUEST_RANGE("Request-Range"),
    REFERER("Referer"),
    httpHeaderField("TE"),
    USER_AGENT("User-Agent"),
    X_FORWARDED_FOR("X-Forwarded-For"),
    X_FORWARDED_PORT("X-Forwarded-Port"),
    X_FORWARDED_PROTO("X-Forwarded-Proto"),
    X_FORWARDED_SERVER("X-Forwarded-Server"),
    X_FORWARDED_HOST("X-Forwarded-Host"),
    ACCEPT_RANGES("Accept-Ranges"),
    AGE("Age"),
    ETAG("ETag"),
    LOCATION("Location"),
    PROXY_AUTHENTICATE("Proxy-Authenticate"),
    RETRY_AFTER("Retry-After"),
    SERVER("Server"),
    SERVLET_ENGINE("Servlet-Engine"),
    VARY("Vary"),
    WWW_AUTHENTICATE("WWW-Authenticate"),
    ORIGIN("Origin"),
    SEC_WEBSOCKET_KEY("Sec-WebSocket-Key"),
    SEC_WEBSOCKET_VERSION("Sec-WebSocket-Version"),
    SEC_WEBSOCKET_EXTENSIONS("Sec-WebSocket-Extensions"),
    SEC_WEBSOCKET_PROTOCOL("Sec-WebSocket-Protocol"),
    SEC_WEBSOCKET_ACCEPT("Sec-WebSocket-Accept"),
    COOKIE("Cookie"),
    SET_COOKIE("Set-Cookie"),
    SET_COOKIE2("Set-Cookie2"),
    MIME_VERSION("MIME-Version"),
    IDENTITY("identity"),
    X_POWERED_BY("X-Powered-By"),
    HTTP2_SETTINGS("HTTP2-Settings"),
    STRICT_TRANSPORT_SECURITY("Strict-Transport-Security"),
    METHOD(":method", true),
    SCHEME(":scheme", true),
    AUTHORITY(":authority", true),
    PATH(":path", true),
    STATUS(":status", true),
    UNKNOWN("::UNKNOWN::", true);

    public static final HeaderMap<HttpHeader> HEADER_MAP;
    private final String name;
    private final String lowerCaseName;
    private final byte[] nameBytes;
    private final byte[] bytesWithColon;
    private final ByteBuffer nameBuffer;
    private final boolean pseudoHeader;

    private HttpHeader(String param3) {
        this(param3, false);
    }

    private HttpHeader(String param3, boolean param4) {
        this.name = param3;
        this.lowerCaseName = StringCache.toLowerCase(param3);
        this.nameBytes = StringCache.decodeHex(param3);
        this.bytesWithColon = StringCache.decodeHex(param3 + ": ");
        this.nameBuffer = ByteBuffer.wrap(this.nameBytes);
        this.pseudoHeader = param4;
    }

    public byte[] getBytesWithColon() {
        return this.bytesWithColon;
    }

    public boolean isNameMatch(String param1) {
        return this.name.equalsIgnoreCase(param1);
    }

    public boolean isPseudoHeader() {
        return this.pseudoHeader;
    }

    public String getHeaderName() {
        return this.name;
    }

    public String toString() {
        return this.name;
    }

    static {
        HEADER_MAP = new CharArrayTrieMap<HttpHeader>(630);
        HttpHeader[] v0 = HttpHeader.values();
        int v1 = v0.length;
        for (int v2 = 0; v2 < v1; ++v2) {
            HttpHeader v3 = v0[v2];
            if (v3 == UNKNOWN || HEADER_MAP.put(v3.toString(), v3)) {
                continue;
            }
            throw new IllegalStateException();
        }
    }
}

