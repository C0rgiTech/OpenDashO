package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CloseableBuffer;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.PropertyBackedAttributes;

public class HttpContextWrapper
implements HttpContext {
    private final HttpContext delegate;

    public static HttpContextWrapper createlsk(HttpContext param0) {
        HttpContextWrapper httpContextWrapper;
        ArgumentAssertions.checkNotNull(param0, "HTTP context");
        if (param0 instanceof HttpContextWrapper) {
            httpContextWrapper = (HttpContextWrapper)param0;
            return httpContextWrapper;
        }
        httpContextWrapper = new HttpContextWrapper(param0);
        return httpContextWrapper;
    }

    public HttpContextWrapper(HttpContext param1) {
        this.delegate = param1;
    }

    public HttpContextWrapper() {
        this.delegate = new PropertyBackedAttributes();
    }

    @Override
    public Object getAttribute(String param1) {
        return this.delegate.getAttribute(param1);
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        this.delegate.setAttribute(param1, param2);
    }

    public <T> T getAttribute(String param1, Class<T> param2) {
        ArgumentAssertions.checkNotNull(param2, "Attribute class");
        var v3 = this.getAttribute(param1);
        if (v3 == null) {
            return null;
        }
        return param2.cast(v3);
    }

    public CloseableBuffer getConnection() {
        return this.getAttribute("http.connection", CloseableBuffer.class);
    }

    public HttpResponse3 getRequest() {
        return this.getAttribute("http.request", HttpResponse3.class);
    }

    public boolean isRequestSent() {
        Boolean v1 = this.getAttribute("http.request_sent", Boolean.class);
        if (v1 == null) return false;
        if (v1 == false) return false;
        return true;
    }

    public HostPort2 getTargetHost() {
        return this.getAttribute("http.target_host", HostPort2.class);
    }
}

