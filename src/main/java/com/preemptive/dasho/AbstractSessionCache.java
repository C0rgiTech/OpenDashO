package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionHandler;
import com.preemptive.dasho.ApiHandlerProvider;
import com.preemptive.dasho.Authentication;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.ServletMappingRegistry;
import com.preemptive.dasho.SessionManager;
import com.preemptive.dasho.SubjectContext;
import java.io.Serializable;
import java.util.Set;
import javax.servlet.ServletRequest;

public abstract class AbstractSessionCache
implements SubjectContext.AuthenticatedContext,
Serializable {
    private static final long serialVersionUID = -6290411814232723403L;
    public String cacheKey;
    public transient CredentialsProvider2 sessionContext;

    public AbstractSessionCache(String param1, CredentialsProvider2 param2) {
        this.cacheKey = param1;
        this.sessionContext = param2;
    }

    @Override
    public String getAuthType() {
        return this.cacheKey;
    }

    @Override
    public CredentialsProvider2 getSessionContext() {
        return this.sessionContext;
    }

    @Override
    public boolean hasRole(CredentialsProvider2.AuthScope param1, String param2) {
        String v3 = null;
        if (param1 != null && param1.getInitParameters() != null) {
            v3 = param1.getInitParameters().get(param2);
        }
        if (v3 == null) {
            v3 = param2;
        }
        if (!"**".equals(v3.trim())) {
            return this.sessionContext.isCredentialsProvided(param2, param1);
        }
        if (this.exists("**")) {
            return this.sessionContext.isCredentialsProvided(param2, param1);
        }
        return true;
    }

    public boolean exists(String param1) {
        Authentication v2 = Authentication.getAuth();
        if (v2 == null) {
            return false;
        }
        if (!(v2 instanceof ServletMappingRegistry)) return false;
        Set<String> v3 = ((ServletMappingRegistry)((Object)v2)).getMappedPaths();
        if (v3 == null) return false;
        if (!v3.contains(param1)) return false;
        return true;
    }

    @Override
    public SubjectContext handleAuthenticated(ServletRequest param1) {
        Authentication v2 = Authentication.getAuth();
        if (v2 != null) {
            v2.setConfiguration(this);
            SessionManager v3 = v2.getUserAuthentication();
            if (v3 instanceof AbstractSessionHandler) {
                ((AbstractSessionHandler)v3).checkRequestedSessionId(param1);
                return new ApiHandlerProvider((AbstractSessionHandler)v3);
            }
        }
        return null;
    }
}

