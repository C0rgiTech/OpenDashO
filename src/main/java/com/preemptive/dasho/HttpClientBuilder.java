package com.preemptive.dasho;

import com.preemptive.dasho.AcceptEncodingInterceptor;
import com.preemptive.dasho.AlternateFlagStrategyFactory;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.AuthCacheHandler;
import com.preemptive.dasho.AuthScopeCredentialsProvider;
import com.preemptive.dasho.AuthenticationScopeCache;
import com.preemptive.dasho.BackoffManager;
import com.preemptive.dasho.BackoffRequestExecutor;
import com.preemptive.dasho.BasicSchemeFactory;
import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.ClientConnectionManager;
import com.preemptive.dasho.ClientRequestExecutor;
import com.preemptive.dasho.CloseableHttpClient;
import com.preemptive.dasho.CombinedAttribute;
import com.preemptive.dasho.ConnectionBackoffStrategy;
import com.preemptive.dasho.ConnectionPool;
import com.preemptive.dasho.ContentDecoderRegistry;
import com.preemptive.dasho.ContentLengthReader;
import com.preemptive.dasho.ContinueExpectationChecker;
import com.preemptive.dasho.CookieSpecProvider;
import com.preemptive.dasho.CookieSpecRegistryFactory;
import com.preemptive.dasho.CookieStore;
import com.preemptive.dasho.CookieStoreImpl;
import com.preemptive.dasho.CredentialsProvider;
import com.preemptive.dasho.DefaultConnectionReuseStrategy;
import com.preemptive.dasho.DefaultHeadersRequestInterceptor;
import com.preemptive.dasho.DefaultHostnameVerifier;
import com.preemptive.dasho.DefaultKeepAliveStrategy;
import com.preemptive.dasho.DefaultPortResolver;
import com.preemptive.dasho.DefaultRedirectStrategy;
import com.preemptive.dasho.DefaultRetryPolicy;
import com.preemptive.dasho.DefaultRoutePlanner;
import com.preemptive.dasho.DigestSchemeFactory;
import com.preemptive.dasho.DomainSuffixMatcher;
import com.preemptive.dasho.ElementVisitor;
import com.preemptive.dasho.FlagPairStrategyFactory;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HostResolver2;
import com.preemptive.dasho.HttpConnectionFactory;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpRequestDispatcher;
import com.preemptive.dasho.HttpRequestExecutor;
import com.preemptive.dasho.HttpRequestRetryHandler;
import com.preemptive.dasho.IdleConnectionEvictor;
import com.preemptive.dasho.InputStreamDecorator;
import com.preemptive.dasho.InsnVisitCallbacks;
import com.preemptive.dasho.InstructionEmitter;
import com.preemptive.dasho.ItemRegistryBuilder;
import com.preemptive.dasho.LoginServiceAuthenticator;
import com.preemptive.dasho.MainClientExec;
import com.preemptive.dasho.MessageHandlingConfig;
import com.preemptive.dasho.NoopUserTokenHandler;
import com.preemptive.dasho.PairsBuilder;
import com.preemptive.dasho.PoolingConnectionManager;
import com.preemptive.dasho.PropertyValueResolver;
import com.preemptive.dasho.ProxyAuthenticationRequired;
import com.preemptive.dasho.ProxyConnectionInterceptor;
import com.preemptive.dasho.ProxySelectorRoutePlanner;
import com.preemptive.dasho.PublicSuffixListProvider;
import com.preemptive.dasho.RejectAllFilter;
import com.preemptive.dasho.RequestContentInterceptor;
import com.preemptive.dasho.RequestCookieHandler;
import com.preemptive.dasho.RequestDirector;
import com.preemptive.dasho.RequestExpectContinue;
import com.preemptive.dasho.RequestTargetHost;
import com.preemptive.dasho.ResourceUriResolver;
import com.preemptive.dasho.ResponseCookieProcessor;
import com.preemptive.dasho.RetryRequestExecutor;
import com.preemptive.dasho.RetryingHttpRequestExecutor;
import com.preemptive.dasho.RouteExecutor;
import com.preemptive.dasho.SchemePortResolver;
import com.preemptive.dasho.ServiceUnavailableRetryStrategy;
import com.preemptive.dasho.SessionFactory;
import com.preemptive.dasho.SocketConnector;
import com.preemptive.dasho.SocketConnector2;
import com.preemptive.dasho.SocketConnector3;
import com.preemptive.dasho.SocketFactoryRegistry;
import com.preemptive.dasho.SocketOptions;
import com.preemptive.dasho.SslContexts;
import com.preemptive.dasho.StaticProxyRoutePlanner;
import com.preemptive.dasho.StringFunction;
import com.preemptive.dasho.TextPredicates;
import com.preemptive.dasho.Unauthorized;
import com.preemptive.dasho.UserAgentRequestInterceptor;
import com.preemptive.dasho.VersionInfo;
import java.io.Closeable;
import java.io.IOException;
import java.net.ProxySelector;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

public class HttpClientBuilder {
    private ConnectionPool sslSocketFactoryBuilder;
    private HostnameVerifier hostnameVerifier;
    private SocketConnector sslSocketFactoryProvider;
    private SSLContext sslContext;
    private ClientConnectionManager connectionManager;
    private boolean disableConnectionState;
    private SchemePortResolver schemePortResolver;
    private ContinueExpectationChecker connectionReuseStrategy;
    private ContentLengthReader retryHandler;
    private InsnVisitCallbacks backoffManager;
    private InsnVisitCallbacks connectionBackoffManager;
    private PropertyValueResolver redirectStrategy;
    private InstructionEmitter authSchemeRegistryBuilder;
    private HostResolver2 requestConfig;
    private LinkedList<ChannelVisitor> requestInterceptors;
    private LinkedList<ChannelVisitor> additionalRequestInterceptors;
    private LinkedList<ElementVisitor> responseInterceptors;
    private LinkedList<ElementVisitor> additionalResponseInterceptors;
    private HttpRequestRetryHandler userTokenHandler;
    private RouteExecutor routePlannerImpl;
    private ResourceUriResolver backoffStrategy;
    private ConnectionBackoffStrategy credentialsProvider;
    private BackoffManager authCache;
    private ServiceUnavailableRetryStrategy execInterceptor;
    private StringFunction<HttpConnectionFactory> authSchemeRegistry;
    private StringFunction<CookieSpecProvider> cookieSpecRegistry;
    private Map<String, InputStreamDecorator> defaultHeaderMap;
    private CookieStore httpProcessor;
    private CredentialsProvider keepAliveStrategy;
    private String userAgent;
    private HostPort2 proxyHost;
    private Collection<? extends AttributeValue> defaultHeaders;
    private SocketOptions dnsResolver;
    private MessageHandlingConfig socketConfig;
    private HttpRequestConfig defaultConfig;
    private boolean evictExpiredConnections;
    private boolean evictIdleConnections;
    private long maxIdleTime;
    private TimeUnit maxIdleTimeUnit;
    private boolean useSystemProperties;
    private boolean disableContentCompression;
    private boolean disableRedirectHandling;
    private boolean disableCookieManagement;
    private boolean disableAuthCaching;
    private boolean disableAutomaticRetries;
    private boolean disableRedirects;
    private boolean disableUserAgent;
    private int maxConnTotal = 0;
    private int maxConnPerRoute = 0;
    private long connectTimeout = -1L;
    private TimeUnit connectTimeoutUnit = TimeUnit.MILLISECONDS;
    private List<Closeable> closeables;
    private DomainSuffixMatcher clientContext;

    public static HttpClientBuilder create() {
        return new HttpClientBuilder();
    }

    public final HttpClientBuilder setSslSocketFactory(SocketConnector param1) {
        this.sslSocketFactoryProvider = param1;
        return this;
    }

    public final HttpClientBuilder setDefaultConfig(HttpRequestConfig param1) {
        this.defaultConfig = param1;
        return this;
    }

    public final HttpClientBuilder useSystemProperties() {
        this.useSystemProperties = true;
        return this;
    }

    public HttpRequestExecutor createConnectionManager(ConnectionPool param1, ClientConnectionManager param2, ContinueExpectationChecker param3, ContentLengthReader param4, InstructionEmitter param5, InsnVisitCallbacks param6, InsnVisitCallbacks param7, PropertyValueResolver param8) {
        return new HttpRequestDispatcher(param1, param2, param3, param4, param5, param6, param7, param8);
    }

    public HttpRequestExecutor customizeConnectionManager(HttpRequestExecutor param1) {
        return param1;
    }

    public HttpRequestExecutor customizeProtocolProcessor(HttpRequestExecutor param1) {
        return param1;
    }

    private static String[] splitList(String param0) {
        if (TextPredicates.isNumeric(param0)) {
            return null;
        }
        return param0.split(" *, *");
    }

    public CloseableHttpClient build() {
        DomainSuffixMatcher v1 = this.clientContext;
        if (v1 == null) {
            v1 = PublicSuffixListProvider.getInstance();
        }
        ConnectionPool v2 = this.sslSocketFactoryBuilder;
        if (v2 == null) {
            v2 = new ConnectionPool();
        }
        ClientConnectionManager v3 = this.connectionManager;
        if (v3 == null) {
            SocketConnector v4 = this.sslSocketFactoryProvider;
            if (v4 == null) {
                String[] v5 = this.useSystemProperties ? HttpClientBuilder.splitList(System.getProperty("https.protocols")) : null;
                String[] v6 = this.useSystemProperties ? HttpClientBuilder.splitList(System.getProperty("https.cipherSuites")) : null;
                HostnameVerifier v7 = this.hostnameVerifier;
                if (v7 == null) {
                    v7 = new DefaultHostnameVerifier(v1);
                }
                v4 = this.sslContext != null ? new SocketConnector3(this.sslContext, v5, v6, v7) : (this.useSystemProperties ? new SocketConnector3((SSLSocketFactory)SSLSocketFactory.getDefault(), v5, v6, v7) : new SocketConnector3(SslContexts.createContext(), v7));
            }
            PoolingConnectionManager v8 = new PoolingConnectionManager(ItemRegistryBuilder.<SocketConnector2>create().put("http", (SocketConnector2)(Object)SocketFactoryRegistry.getInstance()).put("https", (SocketConnector2)(Object)v4).build(), null, null, this.requestConfig, this.connectTimeout, this.connectTimeoutUnit != null ? this.connectTimeoutUnit : TimeUnit.MILLISECONDS);
            if (this.dnsResolver != null) {
                v8.doRelease(this.dnsResolver);
            }
            if (this.socketConfig != null) {
                v8.setDefaultConnectionConfig(this.socketConfig);
            }
            if (this.useSystemProperties && "true".equalsIgnoreCase(System.getProperty("http.keepAlive", "true"))) {
                int v9 = Integer.parseInt(System.getProperty("http.maxConnections", "5"));
                v8.setDefaultMaxPerRoute(v9);
                v8.setValidateAfterInactivity(2 * v9);
            }
            if (this.maxConnTotal > 0) {
                v8.setValidateAfterInactivity(this.maxConnTotal);
            }
            if (this.maxConnPerRoute > 0) {
                v8.setDefaultMaxPerRoute(this.maxConnPerRoute);
            }
            v3 = v8;
        }
        ContinueExpectationChecker v10 = this.connectionReuseStrategy;
        if (v10 == null) {
            v10 = this.useSystemProperties ? ("true".equalsIgnoreCase(System.getProperty("http.keepAlive", "true")) ? DefaultConnectionReuseStrategy.INSTANCE : RejectAllFilter.INSTANCE) : DefaultConnectionReuseStrategy.INSTANCE;
        }
        ContentLengthReader v11 = this.retryHandler;
        if (v11 == null) {
            v11 = DefaultKeepAliveStrategy.INSTANCE;
        }
        InsnVisitCallbacks v12 = this.backoffManager;
        if (v12 == null) {
            v12 = Unauthorized.INSTANCE;
        }
        InsnVisitCallbacks v13 = this.connectionBackoffManager;
        if (v13 == null) {
            v13 = ProxyAuthenticationRequired.INSTANCE;
        }
        PropertyValueResolver v14 = this.redirectStrategy;
        if (v14 == null) {
            v14 = !this.disableRedirects ? LoginServiceAuthenticator.INSTANCE : NoopUserTokenHandler.INSTANCE;
        }
        String v15 = this.userAgent;
        if (v15 == null) {
            if (this.useSystemProperties) {
                v15 = System.getProperty("http.agent");
            }
            if (v15 == null && !this.disableUserAgent) {
                v15 = VersionInfo.formatVersion("Apache-HttpClient", "org.apache.http.client", this.getClass());
            }
        }
        HttpRequestExecutor v16 = this.createConnectionManager(v2, v3, v10, v11, new CombinedAttribute(new RequestTargetHost(), new UserAgentRequestInterceptor(v15)), v12, v13, v14);
        v16 = this.customizeConnectionManager(v16);
        InstructionEmitter v17 = this.authSchemeRegistryBuilder;
        if (v17 == null) {
            PairsBuilder v18 = PairsBuilder.builder();
            if (this.requestInterceptors != null) {
                Iterator<ChannelVisitor> v19 = this.requestInterceptors.iterator();
                while (v19.hasNext()) {
                    v18.addPrimary(v19.next());
                }
            }
            if (this.responseInterceptors != null) {
                Iterator<ElementVisitor> v20 = this.responseInterceptors.iterator();
                while (v20.hasNext()) {
                    v18.addSecondary(v20.next());
                }
            }
            v18.addAllPrimary2(new DefaultHeadersRequestInterceptor(this.defaultHeaders), new RequestContentInterceptor(), new RequestTargetHost(), new ProxyConnectionInterceptor(), new UserAgentRequestInterceptor(v15), new RequestExpectContinue());
            if (!this.disableAuthCaching) {
                v18.removePrimary2(new RequestCookieHandler());
            }
            if (!this.disableCookieManagement) {
                if (this.defaultHeaderMap != null) {
                    ArrayList<String> v21 = new ArrayList<String>(this.defaultHeaderMap.keySet());
                    Collections.sort(v21);
                    v18.removePrimary2(new AcceptEncodingInterceptor(v21));
                } else {
                    v18.removePrimary2(new AcceptEncodingInterceptor());
                }
            }
            if (!this.disableAutomaticRetries) {
                v18.removePrimary2(new AuthCacheHandler());
            }
            if (!this.disableAuthCaching) {
                v18.removeSecondary2(new ResponseCookieProcessor());
            }
            if (!this.disableCookieManagement) {
                if (this.defaultHeaderMap != null) {
                    ItemRegistryBuilder<InputStreamDecorator> v22 = ItemRegistryBuilder.create();
                    Iterator<Map.Entry<String, InputStreamDecorator>> v23 = this.defaultHeaderMap.entrySet().iterator();
                    while (v23.hasNext()) {
                        Map.Entry<String, InputStreamDecorator> v24 = v23.next();
                        v22.put(v24.getKey(), v24.getValue());
                    }
                    v18.removeSecondary2(new ContentDecoderRegistry(v22.build()));
                } else {
                    v18.removeSecondary2(new ContentDecoderRegistry());
                }
            }
            if (this.additionalRequestInterceptors != null) {
                Iterator<ChannelVisitor> v25 = this.additionalRequestInterceptors.iterator();
                while (v25.hasNext()) {
                    v18.removePrimary(v25.next());
                }
            }
            if (this.additionalResponseInterceptors != null) {
                Iterator<ElementVisitor> v26 = this.additionalResponseInterceptors.iterator();
                while (v26.hasNext()) {
                    v18.removeSecondary(v26.next());
                }
            }
            v17 = v18.build();
        }
        v16 = new RequestDirector(v16, v17);
        v16 = this.customizeProtocolProcessor(v16);
        if (!this.disableRedirectHandling) {
            HttpRequestRetryHandler v27 = this.userTokenHandler;
            if (v27 == null) {
                v27 = DefaultRetryPolicy.INSTANCE;
            }
            v16 = new RetryRequestExecutor(v16, v27);
        }
        RouteExecutor v28 = this.routePlannerImpl;
        if (v28 == null) {
            SchemePortResolver v29 = this.schemePortResolver;
            if (v29 == null) {
                v29 = DefaultPortResolver.INSTANCE;
            }
            v28 = this.proxyHost != null ? new StaticProxyRoutePlanner(this.proxyHost, v29) : (this.useSystemProperties ? new ProxySelectorRoutePlanner(v29, ProxySelector.getDefault()) : new DefaultRoutePlanner(v29));
        }
        ServiceUnavailableRetryStrategy v30 = this.execInterceptor;
        if (v30 != null) {
            v16 = new RetryingHttpRequestExecutor(v16, v30);
        }
        if (!this.disableContentCompression) {
            ResourceUriResolver v31 = this.backoffStrategy;
            if (v31 == null) {
                v31 = DefaultRedirectStrategy.INSTANCE;
            }
            v16 = new ClientRequestExecutor(v16, v28, v31);
        }
        if (this.authCache != null && this.credentialsProvider != null) {
            v16 = new BackoffRequestExecutor(v16, this.credentialsProvider, this.authCache);
        }
        StringFunction<HttpConnectionFactory> v32 = this.authSchemeRegistry;
        if (v32 == null) {
            v32 = ItemRegistryBuilder.<HttpConnectionFactory>create().put("Basic", new BasicSchemeFactory()).put("Digest", (HttpConnectionFactory)(Object)new DigestSchemeFactory()).put("NTLM", (HttpConnectionFactory)(Object)new SessionFactory()).put("Negotiate", (HttpConnectionFactory)(Object)new AlternateFlagStrategyFactory()).put("Kerberos", (HttpConnectionFactory)(Object)new FlagPairStrategyFactory()).build();
        }
        StringFunction<CookieSpecProvider> v33 = this.cookieSpecRegistry;
        if (v33 == null) {
            v33 = CookieSpecRegistryFactory.createLookup(v1);
        }
        CookieStore v34 = this.httpProcessor;
        if (v34 == null) {
            v34 = new CookieStoreImpl();
        }
        CredentialsProvider v35 = this.keepAliveStrategy;
        if (v35 == null) {
            v35 = this.useSystemProperties ? new AuthScopeCredentialsProvider() : new AuthenticationScopeCache();
        }
        ArrayList<Closeable> v36 = this.closeables != null ? new ArrayList<Closeable>(this.closeables) : null;
        final ClientConnectionManager v37 = v3;
        if (!this.disableConnectionState) {
            if (v36 == null) {
                v36 = new ArrayList<Closeable>(1);
            }
            if (this.evictExpiredConnections || this.evictIdleConnections) {
                final IdleConnectionEvictor v38 = new IdleConnectionEvictor(v3, this.maxIdleTime > 0L ? this.maxIdleTime : 10L, this.maxIdleTimeUnit != null ? this.maxIdleTimeUnit : TimeUnit.SECONDS, this.maxIdleTime, this.maxIdleTimeUnit);
                v36.add(new Closeable(){

                    @Override
                    public void close() throws IOException {
                        v38.shutdown();
                        try {
                            v38.evictIdleConnections(1L, TimeUnit.SECONDS);
                        }
                        catch (InterruptedException interruptedException) {
                            Thread.currentThread().interrupt();
                        }
                    }
                });
                v38.start();
            }
            v36.add(new Closeable(){

                @Override
                public void close() throws IOException {
                    v37.closeExpiredConnections2();
                }
            });
        }
        HttpRequestConfig v39 = this.defaultConfig;
        if (v39 == null) {
            v39 = HttpRequestConfig.DEFAULT_CONFIG;
        }
        return new MainClientExec(v16, v3, v28, v33, v32, v34, v35, v39, v36);
    }
}

