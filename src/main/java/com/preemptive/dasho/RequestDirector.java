package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AuthScope2;
import com.preemptive.dasho.AuthenticationScopeCache;
import com.preemptive.dasho.CredentialsProvider;
import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpExecutionAware;
import com.preemptive.dasho.HttpRequestExecutor;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.InstructionEmitter;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.RequestWrapper;
import com.preemptive.dasho.TypeResolverRegistry;
import com.preemptive.dasho.UriUtils;
import com.preemptive.dasho.UsernamePasswordCredentials;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class RequestDirector
implements HttpRequestExecutor {
    private final ProgressEventListener executorService = TypeResolverRegistry.getResolver(this.getClass());
    private final HttpRequestExecutor requestExecutor;
    private final InstructionEmitter connection;

    public RequestDirector(HttpRequestExecutor param1, InstructionEmitter param2) {
        ArgumentAssertions.checkNotNull(param1, "HTTP client request executor");
        ArgumentAssertions.checkNotNull(param2, "HTTP protocol processor");
        this.requestExecutor = param1;
        this.connection = param2;
    }

    public final void sendRequest(RequestWrapper param1, HttpRouteImpl param2, boolean param3) throws AbstractElement {
        URI v4 = param1.getUri();
        if (v4 == null) return;
        try {
            param1.setUri(UriUtils.rewriteUriWithDefaultPort(v4, param2, param3));
            return;
        }
        catch (URISyntaxException v5) {
            throw new AbstractElement("Invalid URI: " + v4, v5);
        }
    }

    @Override
    public DexBuffer execute(HttpRouteImpl param1, RequestWrapper param2, RequestConfig param3, HttpExecutionAware param4) throws IOException, ParseException {
        DexBuffer v10;
        Object v7;
        URI v6;
        block18: {
            ArgumentAssertions.checkNotNull(param1, "HTTP route");
            ArgumentAssertions.checkNotNull(param2, "HTTP request");
            ArgumentAssertions.checkNotNull(param3, "HTTP context");
            HttpResponse3 v5 = param2.getRequest();
            v6 = null;
            if (v5 instanceof HttpUriRequest) {
                v6 = ((HttpUriRequest)v5).getUri();
            } else {
                v7 = v5.getRequestLine().getReasonPhrase();
                try {
                    v6 = URI.create((String)v7);
                }
                catch (IllegalArgumentException v8) {
                    if (!this.executorService.isProcessRunning()) break block18;
                    this.executorService.processFailure("Unable to parse '" + (String)v7 + "' as a valid URI; " + "request URI and Host header may be inconsistent", v8);
                }
            }
        }
        param2.setUri(v6);
        this.sendRequest(param2, param1, param3.getUserToken().isRedirectsConfigured());
        PropertyStore v7p = param2.getParams();
        HostPort2 v8 = (HostPort2)v7p.getParameter("http.virtual-host");
        if (v8 != null && v8.getPort() == -1) {
            int v9 = param1.getHost().getPort();
            if (v9 != -1) {
                v8 = new HostPort2(v8.getHost(), v9, v8.getScheme());
            }
            if (this.executorService.isProcessRunning()) {
                this.executorService.processData("Using virtual host" + v8);
            }
        }
        HostPort2 v9 = null;
        if (v8 != null) {
            v9 = v8;
        } else if (v6 != null && v6.isAbsolute() && v6.getHost() != null) {
            v9 = new HostPort2(v6.getHost(), v6.getPort(), v6.getScheme());
        }
        if (v9 == null) {
            v9 = param2.getRoute();
        }
        if (v9 == null) {
            v9 = param1.getHost();
        }
        String v10u;
        if (v6 != null && (v10u = v6.getUserInfo()) != null) {
            CredentialsProvider v11 = param3.getSocketConfig();
            if (v11 == null) {
                v11 = new AuthenticationScopeCache();
                param3.setSocketConfig(v11);
            }
            v11.setCredentials(new AuthScope2(v9), new UsernamePasswordCredentials(v10u));
        }
        param3.setAttribute("http.target_host", v9);
        param3.setAttribute("http.route", param1);
        param3.setAttribute("http.request", param2);
        this.connection.process(param2, param3);
        v10 = (DexBuffer)this.requestExecutor.execute(param1, param2, param3, param4);
        try {
            param3.setAttribute("http.response", v10);
            this.connection.writeSecondaryAttributes(v10, param3);
            return v10;
        }
        catch (IOException v11) {
            v10.close();
            throw v11;
        }
        catch (ParseException v11) {
            v10.close();
            throw v11;
        }
        catch (RuntimeException v11) {
            v10.close();
            throw v11;
        }
    }
}

