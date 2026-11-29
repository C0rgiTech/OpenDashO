package com.preemptive.dasho;

import com.preemptive.dasho.AuthCache;
import com.preemptive.dasho.AuthState;
import com.preemptive.dasho.ConnectionEndpoint;
import com.preemptive.dasho.CookieSpec2;
import com.preemptive.dasho.CookieSpecProvider;
import com.preemptive.dasho.CookieStore;
import com.preemptive.dasho.CredentialsProvider;
import com.preemptive.dasho.HttpConnectionFactory;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpContextWrapper;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.StringFunction;
import java.net.URI;
import java.util.List;

public class RequestConfig
extends HttpContextWrapper {
    public static RequestConfig adapt(HttpContext param0) {
        return param0 instanceof RequestConfig ? (RequestConfig)param0 : new RequestConfig(param0);
    }

    public RequestConfig(HttpContext param1) {
        super(param1);
    }

    public RequestConfig() {
    }

    public ConnectionEndpoint getRoute() {
        return (ConnectionEndpoint)this.getAttribute("http.route", HttpRouteImpl.class);
    }

    public List<URI> getRedirectLocations() {
        return (List)this.getAttribute("http.protocol.redirect-locations", List.class);
    }

    public CookieStore getCookieStore() {
        return (CookieStore)this.getAttribute("http.cookie-store", CookieStore.class);
    }

    public CookieSpec2 getCookieSpec() {
        return (CookieSpec2)this.getAttribute("http.cookie-spec", CookieSpec2.class);
    }

    public HttpEndpoint2 getCookieOrigin() {
        return (HttpEndpoint2)this.getAttribute("http.cookie-origin", HttpEndpoint2.class);
    }

    private final <T> StringFunction<T> getTypedParameter(String param1, Class<T> param2) {
        return (StringFunction)this.getAttribute(param1, StringFunction.class);
    }

    public StringFunction<CookieSpecProvider> getCredentialsProvider() {
        return this.getTypedParameter("http.cookiespec-registry", CookieSpecProvider.class);
    }

    public StringFunction<HttpConnectionFactory> getAuthCache() {
        return this.getTypedParameter("http.authscheme-registry", HttpConnectionFactory.class);
    }

    public CredentialsProvider getSocketConfig() {
        return (CredentialsProvider)this.getAttribute("http.auth.credentials-provider", CredentialsProvider.class);
    }

    public void setSocketConfig(CredentialsProvider param1) {
        this.setAttribute("http.auth.credentials-provider", param1);
    }

    public AuthCache getConnectionConfig() {
        return (AuthCache)this.getAttribute("http.auth.auth-cache", AuthCache.class);
    }

    public void setConnectionConfig(AuthCache param1) {
        this.setAttribute("http.auth.auth-cache", param1);
    }

    public AuthState getSchemeRegistry() {
        return (AuthState)this.getAttribute("http.auth.target-scope", AuthState.class);
    }

    public AuthState getAuthSchemeRegistry() {
        return (AuthState)this.getAttribute("http.auth.proxy-scope", AuthState.class);
    }

    public Object getParameter() {
        return this.getAttribute("http.user-token");
    }

    public HttpRequestConfig getUserToken() {
        HttpRequestConfig httpRequestConfig;
        HttpRequestConfig v1 = (HttpRequestConfig)this.getAttribute("http.request-config", HttpRequestConfig.class);
        if (v1 != null) {
            httpRequestConfig = v1;
            return httpRequestConfig;
        }
        httpRequestConfig = HttpRequestConfig.DEFAULT_CONFIG;
        return httpRequestConfig;
    }

    public void setUserToken(HttpRequestConfig param1) {
        this.setAttribute("http.request-config", param1);
    }
}

