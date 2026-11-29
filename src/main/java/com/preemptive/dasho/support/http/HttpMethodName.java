package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.collections.CharArrayTrieMap;
import com.preemptive.dasho.support.collections.DexConstantPool;
import com.preemptive.dasho.support.collections.HeaderMap;
import com.preemptive.dasho.support.text.StringCache;
import java.nio.ByteBuffer;

public enum HttpMethodName {
    GET(Category.IDEMPOTENT),
    HEAD(Category.IDEMPOTENT),
    PUT(Category.IDEMPOTENT),
    DELETE(Category.IDEMPOTENT),
    POST(Category.IDEMPOTENT),
    PATCH(Category.NORMAL),
    OPTIONS(Category.IDEMPOTENT),
    TRACE(Category.IDEMPOTENT),
    CONNECT(Category.SAFE),
    PROPFIND(Category.SAFE),
    PROPPATCH(Category.IDEMPOTENT),
    MKCOL(Category.IDEMPOTENT),
    COPY(Category.NORMAL),
    MOVE(Category.IDEMPOTENT),
    LOCK(Category.IDEMPOTENT),
    UNLOCK(Category.IDEMPOTENT),
    ACL(Category.IDEMPOTENT),
    REPORT(Category.IDEMPOTENT),
    MKACTIVITY(Category.IDEMPOTENT),
    CHECKOUT(Category.IDEMPOTENT),
    MERGE(Category.SAFE),
    MSEARCH(Category.IDEMPOTENT),
    NOTIFY(Category.NORMAL),
    SUBSCRIBE(Category.NORMAL),
    UNSUBSCRIBE(Category.SAFE),
    PURGE(Category.SAFE),
    MKCALENDAR(Category.IDEMPOTENT),
    SEARCH(Category.IDEMPOTENT),
    QUERY(Category.IDEMPOTENT),
    BIND(Category.SAFE),
    REBIND(Category.SAFE),
    UNBIND(Category.SAFE),
    EXTEND(Category.IDEMPOTENT),
    LINK(Category.IDEMPOTENT),
    UNLINK(Category.IDEMPOTENT),
    VIEW(Category.IDEMPOTENT),
    CHECKIN(Category.IDEMPOTENT),
    UPDATE(Category.IDEMPOTENT),
    VERSION_CONTROL(Category.IDEMPOTENT),
    BASELINE_CONTROL(Category.NORMAL);

    private final String httpName;
    private final byte[] asciiBytes;
    private final ByteBuffer asciiBuffer;
    private final Category category;
    public static final HeaderMap<HttpMethodName> CACHE;
    public static final HeaderMap<HttpMethodName> INSENSITIVE_CACHE;
    public static final HeaderMap<HttpMethodName> LOOK_AHEAD_CACHE;
    private static final /* synthetic */ HttpMethodName[] EMPTY;

    public enum Category {
        NORMAL,
        IDEMPOTENT,
        SAFE
    }

    private HttpMethodName(Category param3) {
        this.httpName = this.name().replace('_', '-');
        this.category = param3;
        this.asciiBytes = StringCache.decodeHex(this.httpName);
        this.asciiBuffer = ByteBuffer.wrap(this.asciiBytes);
    }

    public boolean matchesIgnoreCase(String param1) {
        return this.toString().equalsIgnoreCase(param1);
    }

    public String getHttpName() {
        return this.httpName;
    }

    public String toString() {
        return this.httpName;
    }

    public static HttpMethodName parse(ByteBuffer param0) {
        int v1 = param0.remaining();
        if (v1 <= 3) return LOOK_AHEAD_CACHE.readFromBuffer(param0, 0, v1);
        switch (param0.getInt(param0.position())) {
            case 1212498244: {
                if (v1 <= 4) return LOOK_AHEAD_CACHE.readFromBuffer(param0, 0, v1);
                if (param0.get(param0.position() + 4) != 32) return LOOK_AHEAD_CACHE.readFromBuffer(param0, 0, v1);
                return PROPFIND;
            }
            case 1347375956: {
                if (v1 <= 4) return LOOK_AHEAD_CACHE.readFromBuffer(param0, 0, v1);
                if (param0.get(param0.position() + 4) != 32) return LOOK_AHEAD_CACHE.readFromBuffer(param0, 0, v1);
                return SUBSCRIBE;
            }
            case 1094929440: {
                return GET;
            }
            case 1195725856: {
                return CONNECT;
            }
            default: {
                return LOOK_AHEAD_CACHE.readFromBuffer(param0, 0, v1);
            }
            case 1347769376: {
                return SEARCH;
            }
            case 1347569952:
        }
        return UNSUBSCRIBE;
    }

   static {
      EMPTY = new HttpMethodName[]{GET, HEAD, PUT, DELETE, POST, PATCH, OPTIONS, TRACE, CONNECT, PROPFIND, PROPPATCH, MKCOL, COPY, MOVE, LOCK, UNLOCK, ACL, REPORT, MKACTIVITY, CHECKOUT, MERGE, MSEARCH, NOTIFY, SUBSCRIBE, UNSUBSCRIBE, PURGE, MKCALENDAR, SEARCH, QUERY, BIND, REBIND, UNBIND, EXTEND, LINK, UNLINK, VIEW, CHECKIN, UPDATE, VERSION_CONTROL, BASELINE_CONTROL};
      CACHE = new CharArrayTrieMap<HttpMethodName>(252);
      INSENSITIVE_CACHE = new DexConstantPool<HttpMethodName>(false, 300);
      LOOK_AHEAD_CACHE = new DexConstantPool<HttpMethodName>(false, 330);
      for (HttpMethodName v3 : HttpMethodName.values()) {
         if (!CACHE.put(v3.getHttpName(), v3)) {
            throw new IllegalStateException("CACHE too small: " + v3);
         }
         if (!INSENSITIVE_CACHE.put(v3.getHttpName(), v3)) {
            throw new IllegalStateException("INSENSITIVE_CACHE too small: " + v3);
         }
         if (!LOOK_AHEAD_CACHE.put(v3.getHttpName() + ' ', v3)) {
            throw new IllegalStateException("LOOK_AHEAD too small: " + v3);
         }
      }
   }

}
