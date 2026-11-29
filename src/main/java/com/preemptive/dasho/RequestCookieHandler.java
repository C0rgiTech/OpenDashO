package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.ConnectionEndpoint;
import com.preemptive.dasho.CookieSpec2;
import com.preemptive.dasho.CookieSpecProvider;
import com.preemptive.dasho.CookieStore;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.StringFunction;
import com.preemptive.dasho.TextPredicates;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RequestCookieHandler
implements ChannelVisitor {
    private final ProgressEventListener cookieSpecRegistry = TypeResolverRegistry.getResolver(this.getClass());

    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        HttpEndpoint2 httpEndpoint2;
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        ArgumentAssertions.checkNotNull(param2, "HTTP context");
        String v3 = param1.getRequestLine().getStatusLine();
        if (v3.equalsIgnoreCase("CONNECT")) {
            return;
        }
        RequestConfig v4 = RequestConfig.adapt(param2);
        CookieStore v5 = v4.getCookieStore();
        if (v5 == null) {
            this.cookieSpecRegistry.processData("Cookie store not specified in HTTP context");
            return;
        }
        StringFunction<CookieSpecProvider> v6 = v4.getCredentialsProvider();
        if (v6 == null) {
            this.cookieSpecRegistry.processData("CookieSpec registry not specified in HTTP context");
            return;
        }
        HostPort2 v7 = v4.getTargetHost();
        if (v7 == null) {
            this.cookieSpecRegistry.processData("Target host not set in the context");
            return;
        }
        ConnectionEndpoint v8 = v4.getRoute();
        if (v8 == null) {
            this.cookieSpecRegistry.processData("Connection route not set in the context");
            return;
        }
        HttpRequestConfig v9 = v4.getUserToken();
        String v10 = v9.getCookieSpec();
        if (v10 == null) {
            v10 = "default";
        }
        if (this.cookieSpecRegistry.isProcessRunning()) {
            this.cookieSpecRegistry.processData("CookieSpec selected: " + v10);
        }
        URI v11 = null;
        if (param1 instanceof HttpUriRequest) {
            v11 = ((HttpUriRequest)param1).getUri();
        } else {
            try {
                v11 = new URI(param1.getRequestLine().getReasonPhrase());
            }
            catch (URISyntaxException uRISyntaxException) {}
        }
        String v12 = v11 != null ? v11.getPath() : null;
        String v13 = v7.getHost();
        int v14 = v7.getPort();
        if (v14 < 0) {
            v14 = v8.getHost().getPort();
        }
        HttpEndpoint2 v15 = new HttpEndpoint2(v13, v14 >= 0 ? v14 : 0, !TextPredicates.isBlank(v12) ? v12 : "/", v8.isUnixDomain());
        CookieSpecProvider v16 = v6.lookup(v10);
        if (v16 == null) {
            if (!this.cookieSpecRegistry.isProcessRunning()) return;
            this.cookieSpecRegistry.processData("Unsupported cookie policy: " + v10);
            return;
        }
        CookieSpec2 v17 = v16.createCookieSpec(v4);
        List<HttpCookie> v18 = v5.getCookies();
        ArrayList<HttpCookie> v19 = new ArrayList<HttpCookie>();
        Date v20 = new Date();
        boolean v21 = false;
        java.util.Iterator<HttpCookie> v22 = v18.iterator();
        while (true) {
            HttpCookie v23;
            if (!v22.hasNext()) {
                if (v21) {
                    v5.clearExpired(v20);
                }
                if (!v19.isEmpty()) {
                    List<AttributeValue> v25 = v17.formatCookies(v19);
                    java.util.Iterator<AttributeValue> v26 = v25.iterator();
                    while (v26.hasNext()) {
                        AttributeValue v24 = v26.next();
                        param1.addHeader(v24);
                    }
                }
                if (v17.getVersion() > 0 && v17.getVersionHeader() != null) {
                    param1.addHeader(v17.getVersionHeader());
                }
                param2.setAttribute("http.cookie-spec", v17);
                param2.setAttribute("http.cookie-origin", v15);
                return;
            }
            v23 = v22.next();
            if (!v23.isAfterStart(v20)) {
                if (!v17.matchCookie((HttpCookie)v23, v15)) continue;
                if (this.cookieSpecRegistry.isProcessRunning()) {
                    this.cookieSpecRegistry.processData("Cookie " + v23 + " match " + v15);
                }
                v19.add((HttpCookie)v23);
                continue;
            }
            if (this.cookieSpecRegistry.isProcessRunning()) {
                this.cookieSpecRegistry.processData("Cookie " + v23 + " expired");
            }
            v21 = true;
        }
    }
}

