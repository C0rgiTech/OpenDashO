package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AuthState;
import com.preemptive.dasho.ClientConnectionManager;
import com.preemptive.dasho.CloseableHttpClient;
import com.preemptive.dasho.ConnectionConfigHolder;
import com.preemptive.dasho.CookieSpecProvider;
import com.preemptive.dasho.CookieStore;
import com.preemptive.dasho.CredentialsProvider;
import com.preemptive.dasho.DeprecatedNameProvider;
import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpConnectionFactory;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpExecutionAware;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpRequestExecutor;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.HttpTransportException;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.PropertyBackedAttributes;
import com.preemptive.dasho.PropertyStore;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.RequestConfigFactory;
import com.preemptive.dasho.RequestWrapper;
import com.preemptive.dasho.RouteExecutor;
import com.preemptive.dasho.StringFunction;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.Closeable;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

public class MainClientExec
extends CloseableHttpClient
implements ConnectionConfigHolder {
    private final ProgressEventListener executorService = TypeResolverRegistry.getResolver(this.getClass());
    private final HttpRequestExecutor requestExecutor;
    private final ClientConnectionManager connectionManager;
    private final RouteExecutor routePlanner;
    private final StringFunction<CookieSpecProvider> schemeRegistry;
    private final StringFunction<HttpConnectionFactory> protocolProcessor;
    private final CookieStore connectionReuseStrategy;
    private final CredentialsProvider keepAliveStrategy;
    private final HttpRequestConfig requestConfig;
    private final List<Closeable> requestInterceptors;

    public MainClientExec(HttpRequestExecutor param1, ClientConnectionManager param2, RouteExecutor param3, StringFunction<CookieSpecProvider> param4, StringFunction<HttpConnectionFactory> param5, CookieStore param6, CredentialsProvider param7, HttpRequestConfig param8, List<Closeable> param9) {
        ArgumentAssertions.checkNotNull(param1, "HTTP client exec chain");
        ArgumentAssertions.checkNotNull(param2, "HTTP connection manager");
        ArgumentAssertions.checkNotNull(param3, "HTTP route planner");
        this.requestExecutor = param1;
        this.connectionManager = param2;
        this.routePlanner = param3;
        this.schemeRegistry = param4;
        this.protocolProcessor = param5;
        this.connectionReuseStrategy = param6;
        this.keepAliveStrategy = param7;
        this.requestConfig = param8;
        this.requestInterceptors = param9;
    }

    private final HttpRouteImpl execute(HostPort2 param1, HttpResponse3 param2, HttpContext param3) throws ParseException {
        HostPort2 v4 = param1;
        if (v4 == null) {
            v4 = (HostPort2)param2.getParams().getParameter("http.default-host");
        }
        return this.routePlanner.determineRoute(v4, param2, param3);
    }

    private final void close(RequestConfig param1) {
        if (param1.getAttribute("http.auth.target-scope") == null) {
            param1.setAttribute("http.auth.target-scope", new AuthState());
        }
        if (param1.getAttribute("http.auth.proxy-scope") == null) {
            param1.setAttribute("http.auth.proxy-scope", new AuthState());
        }
        if (param1.getAttribute("http.authscheme-registry") == null) {
            param1.setAttribute("http.authscheme-registry", this.protocolProcessor);
        }
        if (param1.getAttribute("http.cookiespec-registry") == null) {
            param1.setAttribute("http.cookiespec-registry", this.schemeRegistry);
        }
        if (param1.getAttribute("http.cookie-store") == null) {
            param1.setAttribute("http.cookie-store", this.connectionReuseStrategy);
        }
        if (param1.getAttribute("http.auth.credentials-provider") == null) {
            param1.setAttribute("http.auth.credentials-provider", this.keepAliveStrategy);
        }
        if (param1.getAttribute("http.request-config") != null) return;
        param1.setAttribute("http.request-config", this.requestConfig);
    }

    @Override
    public DexBuffer executeInternal(HostPort2 param1, HttpResponse3 param2, HttpContext param3) throws IOException, HttpTransportException {
        ArgumentAssertions.checkNotNull(param2, "HTTP request");
        HttpExecutionAware v4 = null;
        if (param2 instanceof HttpExecutionAware) {
            v4 = (HttpExecutionAware)((Object)param2);
        }
        try {
            Object v8;
            RequestWrapper v5 = RequestWrapper.wrap(param2, param1);
            RequestConfig v6 = RequestConfig.adapt(param3 != null ? param3 : new PropertyBackedAttributes());
            HttpRequestConfig v7 = null;
            if (param2 instanceof ConnectionConfigHolder) {
                v7 = ((ConnectionConfigHolder)((Object)param2)).getConfig();
            }
            if (v7 == null) {
                v8 = param2.getParams();
                if (v8 instanceof DeprecatedNameProvider) {
                    if (!((DeprecatedNameProvider)v8).getParameterNames().isEmpty()) {
                        v7 = RequestConfigFactory.fromParams((PropertyStore)v8, this.requestConfig);
                    }
                } else {
                    v7 = RequestConfigFactory.fromParams((PropertyStore)v8, this.requestConfig);
                }
            }
            if (v7 != null) {
                v6.setUserToken(v7);
            }
            this.close(v6);
            v8 = this.execute(param1, v5, v6);
            return this.requestExecutor.execute((HttpRouteImpl)v8, v5, v6, v4);
        }
        catch (ParseException v5) {
            throw new HttpTransportException(v5);
        }
    }

    @Override
    public HttpRequestConfig getConfig() {
        return this.requestConfig;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Lifted jumps to return sites
     */
    @Override
    public void close() {
        if (this.requestInterceptors == null) return;
        Iterator<Closeable> v1 = this.requestInterceptors.iterator();
        while (v1.hasNext()) {
            Closeable v2 = v1.next();
            try {
                v2.close();
            }
            catch (IOException v3) {
            }
        }
    }
}

