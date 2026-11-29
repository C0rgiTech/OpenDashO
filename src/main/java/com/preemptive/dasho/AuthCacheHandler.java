package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AuthCache;
import com.preemptive.dasho.AuthScope2;
import com.preemptive.dasho.AuthState;
import com.preemptive.dasho.ChallengeState;
import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.ConnectionEndpoint;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.CredentialsProvider;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpClientConnection2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;

public class AuthCacheHandler
implements ChannelVisitor {
    private final ProgressEventListener log = TypeResolverRegistry.getResolver(this.getClass());

    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        HttpClientConnection2 v11;
        Object v9;
        AuthState v8;
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        ArgumentAssertions.checkNotNull(param2, "HTTP context");
        RequestConfig v3 = RequestConfig.adapt(param2);
        AuthCache v4 = v3.getConnectionConfig();
        if (v4 == null) {
            this.log.processData("Auth cache not set in the context");
            return;
        }
        CredentialsProvider v5 = v3.getSocketConfig();
        if (v5 == null) {
            this.log.processData("Credentials provider not set in the context");
            return;
        }
        ConnectionEndpoint v6 = v3.getRoute();
        if (v6 == null) {
            this.log.processData("Route info not set in the context");
            return;
        }
        HostPort2 v7 = v3.getTargetHost();
        if (v7 == null) {
            this.log.processData("Target host not set in the context");
            return;
        }
        if (v7.getPort() < 0) {
            v7 = new HostPort2(v7.getHost(), v6.getHost().getPort(), v7.getScheme());
        }
        if ((v8 = v3.getSchemeRegistry()) != null && v8.getState() == ChallengeState.UNCHALLENGED && (v9 = v4.getScheme(v7)) != null) {
            this.createContext(v7, (HttpClientConnection2)v9, v8, v5);
        }
        v9 = v6.getLocalHost();
        AuthState v10 = v3.getAuthSchemeRegistry();
        if (v9 != null && v10 != null && v10.getState() == ChallengeState.UNCHALLENGED && (v11 = v4.getScheme((HostPort2)v9)) != null) {
            this.createContext((HostPort2)v9, v11, v10, v5);
        }
    }

    private final void createContext(HostPort2 param1, HttpClientConnection2 param2, AuthState param3, CredentialsProvider param4) {
        AuthScope2 v6;
        Credentials2 v7;
        String v5 = param2.getSchemeName();
        if (this.log.isProcessRunning()) {
            this.log.processData("Re-using cached '" + v5 + "' auth scheme for " + param1);
        }
        if ((v7 = param4.getScope(v6 = new AuthScope2(param1, AuthScope2.scheme, v5))) != null) {
            param3.update(param2, v7);
            return;
        }
        this.log.processData("No credentials for preemptive authentication");
    }
}

