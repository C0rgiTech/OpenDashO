package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.AttributeContext;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

public class AsyncRequestWrapper
extends AttributeContext.Wrapper {
    private String requestUri;
    private String contextPath;
    private String servletPath;
    private String pathInfo;
    private String queryString;

    public AsyncRequestWrapper(AttributeContext param1, String param2, String param3, String param4, String param5, String param6) {
        super(param1);
        this.requestUri = param2;
        this.contextPath = param3;
        this.servletPath = param4;
        this.pathInfo = param5;
        this.queryString = param6;
    }

    @Override
    public Object getAttribute(String param1) {
        int v2 = -1;
        switch (param1.hashCode()) {
            case -976679287: {
                if (!param1.equals("javax.servlet.async.request_uri")) break;
                v2 = 0;
                break;
            }
            case -398790776: {
                if (!param1.equals("javax.servlet.async.context_path")) break;
                v2 = 1;
                break;
            }
            case 79701563: {
                if (!param1.equals("javax.servlet.async.query_string")) break;
                v2 = 4;
                break;
            }
            case -697442667: {
                if (!param1.equals("javax.servlet.async.path_info")) break;
                v2 = 3;
                break;
            }
            case 1982251186: {
                if (!param1.equals("javax.servlet.async.servlet_path")) break;
                v2 = 2;
                break;
            }
        }
        switch (v2) {
            case 2: {
                return this.servletPath;
            }
            case 3: {
                return this.pathInfo;
            }
            case 1: {
                return this.contextPath;
            }
            case 0: {
                return this.requestUri;
            }
            default: {
                return super.getAttribute(param1);
            }
            case 4:
        }
        return this.queryString;
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        HashSet<String> v1 = new HashSet<String>();
        Enumeration<String> existing = super.getAttributeNames();
        while (existing.hasMoreElements()) {
            String name = existing.nextElement();
            if (!name.startsWith("javax.servlet.async.")) {
                v1.add(name);
            }
        }
        if (this.requestUri != null) {
            v1.add("javax.servlet.async.request_uri");
        }
        if (this.contextPath != null) {
            v1.add("javax.servlet.async.context_path");
        }
        if (this.servletPath != null) {
            v1.add("javax.servlet.async.servlet_path");
        }
        if (this.pathInfo != null) {
            v1.add("javax.servlet.async.path_info");
        }
        if (this.queryString != null) {
            v1.add("javax.servlet.async.query_string");
        }
        return Collections.enumeration(v1);
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        int v3 = -1;
        switch (param1.hashCode()) {
            case -697442667: {
                if (!param1.equals("javax.servlet.async.path_info")) break;
                v3 = 3;
                break;
            }
            case -976679287: {
                if (!param1.equals("javax.servlet.async.request_uri")) break;
                v3 = 0;
                break;
            }
            case -398790776: {
                if (!param1.equals("javax.servlet.async.context_path")) break;
                v3 = 1;
                break;
            }
            case 1982251186: {
                if (!param1.equals("javax.servlet.async.servlet_path")) break;
                v3 = 2;
                break;
            }
            case 79701563: {
                if (!param1.equals("javax.servlet.async.query_string")) break;
                v3 = 4;
                break;
            }
        }
        switch (v3) {
            case 2: {
                this.servletPath = (String)param2;
                return;
            }
            default: {
                super.setAttribute(param1, param2);
                return;
            }
            case 4: {
                this.queryString = (String)param2;
                return;
            }
            case 1: {
                this.contextPath = (String)param2;
                return;
            }
            case 3: {
                this.pathInfo = (String)param2;
                return;
            }
            case 0:
        }
        this.requestUri = (String)param2;
    }

    @Override
    public void clear() {
        this.requestUri = null;
        this.contextPath = null;
        this.servletPath = null;
        this.pathInfo = null;
        this.queryString = null;
        super.clear();
    }

    public static void setAsyncAttributes(AttributeContext param0, String param1, String param2, String param3, String param4, String param5) {
        if (param1 != null) {
            param0.setAttribute("javax.servlet.async.request_uri", param1);
        }
        if (param2 != null) {
            param0.setAttribute("javax.servlet.async.context_path", param2);
        }
        if (param3 != null) {
            param0.setAttribute("javax.servlet.async.servlet_path", param3);
        }
        if (param4 != null) {
            param0.setAttribute("javax.servlet.async.path_info", param4);
        }
        if (param5 == null) return;
        param0.setAttribute("javax.servlet.async.query_string", param5);
    }
}
