package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.DefaultPortResolver;
import com.preemptive.dasho.support.http.HostPort2;
import com.preemptive.dasho.support.http.HttpClientConnection2;
import com.preemptive.dasho.support.logging.ProgressEventListener;
import com.preemptive.dasho.support.http.SchemePortResolver;
import com.preemptive.dasho.bytecode.analysis.TypeResolverRegistry;
import com.preemptive.dasho.support.logging.UnsupportedSchemeException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AuthSchemeCache
implements AuthCache {
    private final ProgressEventListener logger = TypeResolverRegistry.getResolver(this.getClass());
    private final Map<HostPort2, byte[]> authCache = new ConcurrentHashMap<HostPort2, byte[]>();
    private final SchemePortResolver connectionManager;

    public AuthSchemeCache(SchemePortResolver param1) {
        this.connectionManager = param1 != null ? param1 : DefaultPortResolver.INSTANCE;
    }

    public AuthSchemeCache() {
        this(null);
    }

    public HostPort2 getCacheKey(HostPort2 param1) {
        if (param1.getPort() > 0) return param1;
        try {
            int v2 = this.connectionManager.getPort(param1);
            return new HostPort2(param1.getHost(), v2, param1.getScheme());
        }
        catch (UnsupportedSchemeException unsupportedSchemeException) {
            return param1;
        }
    }

    @Override
    public void putScheme(HostPort2 param1, HttpClientConnection2 param2) {
        ArgumentAssertions.checkNotNull(param1, "HTTP host");
        if (param2 == null) {
            return;
        }
        if (!(param2 instanceof Serializable)) {
            if (!this.logger.isProcessRunning()) return;
            this.logger.processData("Auth scheme " + param2.getClass() + " is not serializable");
            return;
        }
        try {
            ByteArrayOutputStream v3 = new ByteArrayOutputStream();
            ObjectOutputStream v4 = new ObjectOutputStream(v3);
            v4.writeObject(param2);
            v4.close();
            this.authCache.put(this.getCacheKey(param1), v3.toByteArray());
            return;
        }
        catch (IOException v3) {
            if (!this.logger.isProcessCancelled()) return;
            this.logger.processError("Unexpected I/O error while serializing auth scheme", v3);
            return;
        }
    }

    @Override
    public HttpClientConnection2 getScheme(HostPort2 param1) {
        ArgumentAssertions.checkNotNull(param1, "HTTP host");
        byte[] v2 = this.authCache.get(this.getCacheKey(param1));
        if (v2 == null) return null;
        try {
            ByteArrayInputStream v3 = new ByteArrayInputStream(v2);
            ObjectInputStream v4 = new ObjectInputStream(v3);
            HttpClientConnection2 v5 = (HttpClientConnection2)v4.readObject();
            v4.close();
            return v5;
        }
        catch (IOException v3) {
            if (!this.logger.isProcessCancelled()) return null;
            this.logger.processError("Unexpected I/O error while de-serializing auth scheme", v3);
            return null;
        }
        catch (ClassNotFoundException v3) {
            if (!this.logger.isProcessCancelled()) return null;
            this.logger.processError("Unexpected error while de-serializing auth scheme", v3);
            return null;
        }
    }

    @Override
    public void evictScheme(HostPort2 param1) {
        ArgumentAssertions.checkNotNull(param1, "HTTP host");
        this.authCache.remove(this.getCacheKey(param1));
    }

    public String toString() {
        return this.authCache.toString();
    }
}
