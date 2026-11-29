package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.support.http.HttpRequestConfig;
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
