package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpGetRequest;
import com.preemptive.dasho.HttpHeadRequest;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.Preconditions3;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RedirectException2;
import com.preemptive.dasho.RequestBuilder;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.ResourceUriResolver;
import com.preemptive.dasho.TypeResolverRegistry;
import com.preemptive.dasho.UriList;
import com.preemptive.dasho.UriUtils;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;

public class DefaultRedirectStrategy
implements ResourceUriResolver {
    private final ProgressEventListener LOGGER = TypeResolverRegistry.getResolver(this.getClass());
    public static final DefaultRedirectStrategy INSTANCE = new DefaultRedirectStrategy();
    private final String[] allowedMethods;

    public DefaultRedirectStrategy() {
        this(new String[]{"GET", "HEAD"});
    }

    public DefaultRedirectStrategy(String[] param1) {
        String[] v2 = param1.clone();
        Arrays.sort(v2);
        this.allowedMethods = v2;
    }

    @Override
    public boolean isRedirected(HttpResponse3 param1, HttpResponse param2, HttpContext param3) throws AbstractElement {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        ArgumentAssertions.checkNotNull(param2, "HTTP response");
        int v4 = param2.getStatusLine().getStatusCode();
        String v5 = param1.getRequestLine().getStatusLine();
        AttributeValue v6 = param2.getFirstHeader("location");
        switch (v4) {
            default: {
                return false;
            }
            case 303: {
                return true;
            }
            case 302: {
                if (!this.isRedirectableMethod(v5)) return false;
                if (v6 == null) return false;
                return true;
            }
            case 301: 
            case 307: 
            case 308: 
        }
        return this.isRedirectableMethod(v5);
    }

    public URI getLocationURI(HttpResponse3 param1, HttpResponse param2, HttpContext param3) throws AbstractElement {
        Object v92;
        URI v8;
        HttpRequestConfig v7;
        RequestConfig v4;
        block8: {
            ArgumentAssertions.checkNotNull(param1, "HTTP request");
            ArgumentAssertions.checkNotNull(param2, "HTTP response");
            ArgumentAssertions.checkNotNull(param3, "HTTP context");
            v4 = RequestConfig.adapt(param3);
            AttributeValue v5 = param2.getFirstHeader("location");
            if (v5 == null) {
                throw new AbstractElement("Received redirect response " + param2.getStatusLine() + " but no location header");
            }
            String v6 = v5.getValue();
            if (this.LOGGER.isProcessRunning()) {
                this.LOGGER.processData("Redirect requested to location '" + v6 + "'");
            }
            v7 = v4.getUserToken();
            v8 = this.createLocationURI(v6);
            try {
                if (v7.isRedirectsConfigured()) {
                    v8 = UriUtils.extractPath(v8);
                }
                if (v8.isAbsolute()) break block8;
                if (!v7.isRelativeRedirectsAllowed()) {
                    throw new AbstractElement("Relative redirect location '" + v8 + "' not allowed");
                }
                v92 = v4.getTargetHost();
                Preconditions3.checkNotNull(v92, "Target host");
                URI v10 = new URI(param1.getRequestLine().getReasonPhrase());
                URI v11 = UriUtils.rewriteUri(v10, (HostPort2)v92, !v7.isRedirectsConfigured() ? UriUtils.NO_FLAGS : UriUtils.NORMALIZE_FLAG);
                v8 = UriUtils.resolve(v11, v8);
            }
            catch (URISyntaxException v93) {
                throw new AbstractElement(v93.getMessage(), v93);
            }
        }
        if ((v92 = (UriList)v4.getAttribute("http.protocol.redirect-locations")) == null) {
            v92 = new UriList();
            param3.setAttribute("http.protocol.redirect-locations", v92);
        }
        if (!v7.isAuthenticationEnabled() && ((UriList)v92).contains(v8)) {
            throw new RedirectException2("Circular redirect to '" + v8 + "'");
        }
        ((UriList)v92).add(v8);
        return v8;
    }

    public URI createLocationURI(String param1) throws AbstractElement {
        URI uRI;
        try {
            uRI = new URI(param1);
        }
        catch (URISyntaxException v2) {
            throw new AbstractElement("Invalid redirect URI: " + param1, v2);
        }
        return uRI;
    }

    public boolean isRedirectableMethod(String param1) {
        if (Arrays.binarySearch(this.allowedMethods, param1) < 0) return false;
        return true;
    }

    @Override
    public HttpUriRequest createRedirectRequest(HttpResponse3 param1, HttpResponse param2, HttpContext param3) throws AbstractElement {
        HttpUriRequest httpUriRequest;
        URI v4 = this.getLocationURI(param1, param2, param3);
        String v5 = param1.getRequestLine().getStatusLine();
        if (v5.equalsIgnoreCase("HEAD")) {
            return new HttpHeadRequest(v4);
        }
        if (v5.equalsIgnoreCase("GET")) {
            return new HttpGetRequest(v4);
        }
        int v6 = param2.getStatusLine().getStatusCode();
        if (v6 == 307 || v6 == 308) {
            httpUriRequest = RequestBuilder.copy(param1).setUri(v4).build();
            return httpUriRequest;
        }
        httpUriRequest = new HttpGetRequest(v4);
        return httpUriRequest;
    }
}

