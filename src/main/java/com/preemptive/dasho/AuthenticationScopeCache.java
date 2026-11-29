package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AuthScope2;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.CredentialsProvider;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AuthenticationScopeCache
implements CredentialsProvider {
    private final ConcurrentHashMap<AuthScope2, Credentials2> scopeCache = new ConcurrentHashMap();

    @Override
    public void setCredentials(AuthScope2 param1, Credentials2 param2) {
        ArgumentAssertions.checkNotNull(param1, "Authentication scope");
        this.scopeCache.put(param1, param2);
    }

    private static Credentials2 resolveScope(Map<AuthScope2, Credentials2> param0, AuthScope2 param1) {
        Credentials2 v2 = param0.get(param1);
        if (v2 != null) return v2;
        int v3 = -1;
        AuthScope2 v4 = null;
        Iterator<AuthScope2> v5 = param0.keySet().iterator();
        while (true) {
            if (!v5.hasNext()) {
                if (v4 == null) return v2;
                return param0.get(v4);
            }
            AuthScope2 v6 = v5.next();
            int v7 = param1.compareTo(v6);
            if (v7 <= v3) continue;
            v3 = v7;
            v4 = v6;
        }
    }

    @Override
    public Credentials2 getScope(AuthScope2 param1) {
        ArgumentAssertions.checkNotNull(param1, "Authentication scope");
        return AuthenticationScopeCache.resolveScope(this.scopeCache, param1);
    }

    public String toString() {
        return this.scopeCache.toString();
    }
}

