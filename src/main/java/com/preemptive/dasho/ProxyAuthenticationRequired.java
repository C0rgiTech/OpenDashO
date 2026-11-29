package com.preemptive.dasho;

import com.preemptive.dasho.AuthSchemeSelector;
import com.preemptive.dasho.HttpRequestConfig;
import java.util.Collection;

public class ProxyAuthenticationRequired
extends AuthSchemeSelector {
    public static final ProxyAuthenticationRequired INSTANCE = new ProxyAuthenticationRequired();

    public ProxyAuthenticationRequired() {
        super(407, "Proxy-Authenticate");
    }

    @Override
    public final Collection<String> getHeaderValues(HttpRequestConfig param1) {
        return param1.getProxyPreferredAuthSchemes();
    }
}

