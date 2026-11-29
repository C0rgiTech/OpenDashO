package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.ContextHandler;
import com.preemptive.dasho.support.http.server.SessionHandler;
import com.preemptive.dasho.support.text.StringCache;

public class NetworkAddress {
    private ContextHandler.Context config;
    private SessionHandler context;
    private String hostName;
    private String address;
    private String bindAddress;

    public NetworkAddress(String param1, ContextHandler.Context param2) {
        if (param2 != null) {
            this.context = (SessionHandler)param2.getContextHandler().getComponent(SessionHandler.class);
        }
        this.hostName = param1;
        this.config = param2;
        this.address = this.resolveAddress(this.config);
        this.bindAddress = this.resolveBindAddress(this.config);
    }

    public String getHostName() {
        return this.hostName;
    }

    public String getAddress() {
        return this.address;
    }

    public String getBindAddress() {
        return this.bindAddress;
    }

    public String toString() {
        return this.hostName + "_" + this.address + "_" + this.bindAddress;
    }

    public void runInContext(Runnable param1) {
        if (this.config != null) {
            this.config.getContextHandler().run(param1);
            return;
        }
        param1.run();
    }

    private final String resolveAddress(ContextHandler.Context param1) {
        if (param1 == null) {
            return "";
        }
        return this.resolveHost(param1.getContextPath());
    }

    private final String resolveBindAddress(ContextHandler.Context param1) {
        if (param1 == null) {
            return "0.0.0.0";
        }
        String[] v2 = param1.getContextHandler().getVirtualHosts();
        if (v2 == null) return "0.0.0.0";
        if (v2.length == 0) return "0.0.0.0";
        if (v2[0] != null) return v2[0];
        return "0.0.0.0";
    }

    private final String resolveHost(String param1) {
        if (param1 == null) {
            return "";
        }
        return StringCache.toUpperCase(param1);
    }
}
