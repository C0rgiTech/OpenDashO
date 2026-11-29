package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.PropertyStore;
import java.net.InetAddress;
import java.util.Collection;

@Deprecated
public final class RequestConfigFactory {
    public static HttpRequestConfig fromParams(PropertyStore param0, HttpRequestConfig param1) {
        String v7;
        Collection v6;
        Collection v5;
        InetAddress v4;
        HttpRequestConfig.Builder v2 = HttpRequestConfig.copyBuilder(param1).setSocketTimeout(param0.getInt("http.socket.timeout", param1.getSocketTimeout())).setStaleConnectionCheckEnabled(param0.getBoolean("http.connection.stalecheck", param1.isStaleConnectionCheckEnabled())).setConnectTimeout(param0.getInt("http.connection.timeout", param1.getConnectTimeout())).setExpectContinueEnabled(param0.getBoolean("http.protocol.expect-continue", param1.isExpectContinueEnabled())).setCircularRedirectsAllowed(param0.getBoolean("http.protocol.handle-authentication", param1.isCircularRedirectsAllowed())).setAuthenticationEnabled(param0.getBoolean("http.protocol.allow-circular-redirects", param1.isAuthenticationEnabled())).setConnectionRequestTimeout((int)param0.getLong("http.conn-manager.timeout", param1.getConnectionRequestTimeout())).setMaxRedirects(param0.getInt("http.protocol.max-redirects", param1.getMaxRedirects())).setRedirectsEnabled(param0.getBoolean("http.protocol.handle-redirects", param1.isRedirectsEnabled())).setRelativeRedirectsAllowed(!param0.getBoolean("http.protocol.reject-relative-redirect", !param1.isRelativeRedirectsAllowed()));
        HostPort2 v3 = (HostPort2)param0.getParameter("http.route.default-proxy");
        if (v3 != null) {
            v2.setProxy(v3);
        }
        if ((v4 = (InetAddress)param0.getParameter("http.route.local-address")) != null) {
            v2.setLocalAddress(v4);
        }
        if ((v5 = (Collection)param0.getParameter("http.auth.target-scheme-pref")) != null) {
            v2.setTargetPreferredAuthSchemes(v5);
        }
        if ((v6 = (Collection)param0.getParameter("http.auth.proxy-scheme-pref")) != null) {
            v2.setProxyPreferredAuthSchemes(v6);
        }
        if ((v7 = (String)param0.getParameter("http.protocol.cookie-policy")) == null) return v2.build();
        v2.setCookieSpec(v7);
        return v2.build();
    }
}

