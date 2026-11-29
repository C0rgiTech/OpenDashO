package com.preemptive.dasho;

import com.preemptive.dasho.RuntimeContext;
import com.preemptive.dasho.UniqueIdGenerator;
import java.net.InetAddress;

public abstract class CachedIdentifierProvider
implements RuntimeContext {
    private String cachedIdentifier = null;
    public boolean enabled = false;
    public final String UNAVAILABLE;

    public CachedIdentifierProvider() {
        this.UNAVAILABLE = "N/A";
    }

    public void setDebugEnabled(boolean param1) {
        this.enabled = param1;
    }

    public boolean isInitialized() {
        return this.enabled;
    }

    private final String computeDefaultIdentifier() {
        return new UniqueIdGenerator().toString();
    }

    public String getErrorMessage() {
        this.resolveIdentifier();
        return this.computeIdentifier();
    }

    public String resolveIdentifier() {
        if (this.cachedIdentifier != null) return this.cachedIdentifier;
        try {
            this.cachedIdentifier = this.computeIdentifier();
            if (this.cachedIdentifier != null) return this.cachedIdentifier;
            this.cachedIdentifier = this.computeDefaultIdentifier();
            CachedIdentifierProvider cachedIdentifierProvider = this;
            cachedIdentifierProvider.acceptIdentifier(cachedIdentifierProvider.cachedIdentifier);
            return this.cachedIdentifier;
        }
        catch (Exception exception) {
            this.cachedIdentifier = null;
            return this.cachedIdentifier;
        }
    }

    public boolean isReportingEnabled() {
        return false;
    }

    public String computeIdentifier() {
        return null;
    }

    public boolean acceptIdentifier(String param1) {
        return false;
    }

    public boolean isIpv4Address(InetAddress param1) {
        if (param1 == null) return false;
        if (param1.getHostAddress().indexOf(58) != -1) return false;
        return true;
    }
}

